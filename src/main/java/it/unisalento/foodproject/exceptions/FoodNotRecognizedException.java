package it.unisalento.foodproject.exceptions;

public class FoodNotRecognizedException extends Exception {
    private float confidence;

    public FoodNotRecognizedException(String message) {
        super(message);
        this.confidence = 0;
    }

    public FoodNotRecognizedException(String message, float confidence) {
        super(message);
        this.confidence = confidence;
    }

    public float getConfidence() {
        return confidence;
    }
}
