package com.example.jpgrabandgofooddeliveryapp.data;

public class OnboardingItem {
    private int animationResId;
    private String title;
    private String description;

    public OnboardingItem(int animationResId, String title, String description) {
        this.animationResId = animationResId;
        this.title = title;
        this.description = description;
    }

    public int getAnimationResId() {
        return animationResId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
