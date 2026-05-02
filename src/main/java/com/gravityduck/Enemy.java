package com.gravityduck;

import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class Enemy {
    protected float x, y;
    protected int width, height;
    protected boolean dead = false;
    protected int currentFrame = 0;
    protected int animationTimer = 0;
    protected int animationSpeed = 10;
    protected int maxFrames = 1;

    public Enemy(float x, float y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void update(Player player);
    public abstract void render(Graphics2D g2d);

    public Rectangle getHitbox() {
        return new Rectangle((int) x, (int) y, width, height);
    }

    public boolean isDead() {
        return dead;
    }
}
