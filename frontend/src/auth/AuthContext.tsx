import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import { api, setUnauthorizedHandler, tokenStore } from "../api/client";
import type { AuthResponse, User } from "../api/types";

type AuthState = {
    user: User | null;
    loading: boolean;
    login: (email: string, password: string) => Promise<void>;
    register: (fullName: string, email: string, password: string) => Promise<void>;
    logout: () => void;
};

const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
    const [user, setUser] = useState<User | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        setUnauthorizedHandler(() => setUser(null));
        if (!tokenStore.get()) {
            setLoading(false);
            return;
        }
        // A token is saved: ask the server who it belongs to (and whether it's still valid)
        api<User>("/auth/me")
            .then(setUser)
            .catch(() => tokenStore.clear())
            .finally(() => setLoading(false));
    }, []);

    function startSession(res: AuthResponse) {
        tokenStore.set(res.accessToken);
        setUser(res.user);
    }

    const value: AuthState = {
        user,
        loading,
        login: async (email, password) =>
            startSession(await api<AuthResponse>("/auth/login", {
                method: "POST",
                body: JSON.stringify({ email, password }),
            })),
        register: async (fullName, email, password) =>
            startSession(await api<AuthResponse>("/auth/register", {
                method: "POST",
                body: JSON.stringify({ fullName, email, password }),
            })),
        logout: () => {
            tokenStore.clear();
            setUser(null);
        },
    };

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
    const ctx = useContext(AuthContext);
    if (!ctx) throw new Error("useAuth must be used inside <AuthProvider>");
    return ctx;
}