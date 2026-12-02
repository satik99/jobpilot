const TOKEN_KEY = "jobpilot.token";

export class ApiError extends Error {
    status: number;
    fieldErrors: Record<string, string>;

    constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
        super(message);
        this.status = status;
        this.fieldErrors = fieldErrors;
    }
}

export const tokenStore = {
    get: () => sessionStorage.getItem(TOKEN_KEY),
    set: (token: string) => sessionStorage.setItem(TOKEN_KEY, token),
    clear: () => sessionStorage.removeItem(TOKEN_KEY),
};

let onUnauthorized: () => void = () => {};
export function setUnauthorizedHandler(fn: () => void) {
    onUnauthorized = fn;
}

/** fetch wrapper: adds the JWT, parses Spring's problem+json errors. */
export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
    const headers = new Headers(options.headers);
    const token = tokenStore.get();
    if (token) headers.set("Authorization", `Bearer ${token}`);
    if (options.body && !(options.body instanceof FormData)) {
        headers.set("Content-Type", "application/json");
    }

    const res = await fetch(`/api${path}`, { ...options, headers });

    if (res.status === 401 && token) {
        tokenStore.clear();   // token expired or tampered
        onUnauthorized();
    }
    if (!res.ok) {
        const problem = await res.json().catch(() => ({}));
        throw new ApiError(res.status, problem.detail ?? `Request failed (${res.status})`, problem.errors ?? {});
    }
    return res.status === 204 ? (undefined as T) : res.json();
}