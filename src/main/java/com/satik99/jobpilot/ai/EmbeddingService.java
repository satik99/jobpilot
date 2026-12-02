package com.satik99.jobpilot.ai;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

@Service
public class EmbeddingService {

    // text-embedding-3-small accepts ~8k tokens; 8k characters stays well under that.
    private static final int MAX_CHARS = 8000;

    private final EmbeddingModel model;

    public EmbeddingService(EmbeddingModel model) {
        this.model = model;
    }

    public float[] embed(String text) {
        String input = text.length() > MAX_CHARS ? text.substring(0, MAX_CHARS) : text;
        return model.embed(input);
    }
}