package com.gravityduck.enemies;

import com.gravityduck.Enemy;
import com.gravityduck.EnemyManager;
import com.gravityduck.Player;
import java.awt.Graphics2D;

public class Fly extends Enemy {
    private float startX, startY;
    private float endX, endY;
    private boolean movingToEnd = true;
    private float speed = 1.5f;

    public Fly(float startX, float startY, float endX, float endY) {
        super(startX, startY, 43, 32);
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        maxFrames = 4; // Only cycle the top 4 frames
        animationSpeed = 4;
    }

    @Override
    public void update(Player player) {
        float targetX = movingToEnd ? endX : startX;
        float targetY = movingToEnd ? endY : startY;

        float dx = targetX - x;
        float dy = targetY - y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist < speed) {
            x = targetX;
            y = targetY;
            movingToEnd = !movingToEnd;
        } else {
            x += (dx / dist) * speed;
            y += (dy / dist) * speed;
        }
        
        animationTimer++;
        if (animationTimer >= animationSpeed) {
            animationTimer = 0;
            currentFrame = (currentFrame + 1) % maxFrames;
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        if (EnemyManager.flyImg != null) {
            int columns = 8;
            int fx = (currentFrame % columns) * width;
            int fy = 0; // Only use top row for now
            
            // Flip towards direction of movement
            float dx = endX - startX;
            if (movingToEnd ? dx < 0 : dx > 0) {
                g2d.drawImage(EnemyManager.flyImg, (int)x + width, (int)y, (int)x, (int)y + height,
                              fx, fy, fx + width, fy + height, null);
            } else {
                g2d.drawImage(EnemyManager.flyImg, (int)x, (int)y, (int)x + width, (int)y + height,
                              fx, fy, fx + width, fy + height, null);
            }
        }
    }
}
