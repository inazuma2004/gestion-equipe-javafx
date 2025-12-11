package com.footcoach.utils;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.util.Duration;

/**
 * Gestionnaire centralisé des animations
 * Fournit des animations prédéfinies réutilisables
 */
public class AnimationManager {
    
    // ========== ANIMATIONS DE FADE IN/OUT ==========
    
    /**
     * Animation de fondu d'entrée
     */
    public static FadeTransition fadeIn(Node node, double durationMs) {
        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        return fade;
    }
    
    /**
     * Animation de fondu de sortie
     */
    public static FadeTransition fadeOut(Node node, double durationMs) {
        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(1);
        fade.setToValue(0);
        return fade;
    }
    
    // ========== ANIMATIONS DE TRANSLATION ==========
    
    /**
     * Animation glissement de gauche vers droite
     */
    public static TranslateTransition slideInFromLeft(Node node, double durationMs, double distance) {
        node.setTranslateX(-distance);
        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setToX(0);
        slide.setCycleCount(1);
        return slide;
    }
    
    /**
     * Animation glissement de droite vers gauche
     */
    public static TranslateTransition slideOutToRight(Node node, double durationMs, double distance) {
        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setToX(distance);
        slide.setCycleCount(1);
        return slide;
    }
    
    /**
     * Animation glissement bas vers haut
     */
    public static TranslateTransition slideInFromBottom(Node node, double durationMs, double distance) {
        node.setTranslateY(distance);
        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setToY(0);
        slide.setCycleCount(1);
        return slide;
    }
    
    // ========== ANIMATIONS D'ÉCHELLE ==========
    
    /**
     * Animation zoom in
     */
    public static ScaleTransition zoomIn(Node node, double durationMs) {
        node.setScaleX(0.5);
        node.setScaleY(0.5);
        ScaleTransition scale = new ScaleTransition(Duration.millis(durationMs), node);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setCycleCount(1);
        return scale;
    }
    
    /**
     * Animation zoom out
     */
    public static ScaleTransition zoomOut(Node node, double durationMs) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(durationMs), node);
        scale.setToX(0.5);
        scale.setToY(0.5);
        scale.setCycleCount(1);
        return scale;
    }
    
    // ========== ANIMATIONS D'IMPULSION ==========
    
    /**
     * Animation d'impulsion (pulse)
     */
    public static ScaleTransition pulse(Node node, double durationMs) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(durationMs), node);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(1.1);
        scale.setToY(1.1);
        scale.setAutoReverse(true);
        scale.setCycleCount(2);
        return scale;
    }
    
    // ========== ANIMATIONS COMBINÉES ==========
    
    /**
     * Animation d'apparition avec glissement et zoom
     */
    public static ParallelTransition entranceAnimation(Node node, double durationMs) {
        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        
        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setFromY(20);
        slide.setToY(0);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(durationMs), node);
        scale.setFromX(0.9);
        scale.setFromY(0.9);
        scale.setToX(1.0);
        scale.setToY(1.0);
        
        return new ParallelTransition(fade, slide, scale);
    }
    
    /**
     * Animation de disparition avec glissement et fade
     */
    public static ParallelTransition exitAnimation(Node node, double durationMs) {
        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(1);
        fade.setToValue(0);
        
        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), node);
        slide.setFromY(0);
        slide.setToY(-20);
        
        return new ParallelTransition(fade, slide);
    }
    
    /**
     * Animation de rotation continue (loader)
     */
    public static RotateTransition rotate(Node node, double durationMs) {
        RotateTransition rotate = new RotateTransition(Duration.millis(durationMs), node);
        rotate.setFromAngle(0);
        rotate.setToAngle(360);
        rotate.setCycleCount(Animation.INDEFINITE);
        return rotate;
    }
    
    // ========== ANIMATIONS SÉQUENTIELLES ==========
    
    /**
     * Crée une séquence d'animations
     */
    public static SequentialTransition sequence(Animation... animations) {
        return new SequentialTransition(animations);
    }
    
    /**
     * Crée des animations parallèles
     */
    public static ParallelTransition parallel(Animation... animations) {
        return new ParallelTransition(animations);
    }
    
    // ========== ANIMATION BOUNCE EFFECT ==========
    
    /**
     * Animation de rebond
     */
    public static SequentialTransition bounce(Node node, double durationMs) {
        TranslateTransition down = new TranslateTransition(Duration.millis(durationMs / 2), node);
        down.setFromY(0);
        down.setToY(10);
        
        TranslateTransition up = new TranslateTransition(Duration.millis(durationMs / 2), node);
        up.setFromY(10);
        up.setToY(0);
        
        return new SequentialTransition(down, up);
    }
    
    // ========== ANIMATION SHAKE EFFECT ==========
    
    /**
     * Animation de secousse (pour erreurs)
     */
    public static SequentialTransition shake(Node node, double durationMs) {
        TranslateTransition left = new TranslateTransition(Duration.millis(durationMs / 4), node);
        left.setFromX(0);
        left.setToX(-5);
        
        TranslateTransition right = new TranslateTransition(Duration.millis(durationMs / 4), node);
        right.setFromX(-5);
        right.setToX(5);
        
        TranslateTransition center = new TranslateTransition(Duration.millis(durationMs / 4), node);
        center.setFromX(5);
        center.setToX(-5);
        
        TranslateTransition finalPos = new TranslateTransition(Duration.millis(durationMs / 4), node);
        finalPos.setFromX(-5);
        finalPos.setToX(0);
        
        return new SequentialTransition(left, right, center, finalPos);
    }
}
