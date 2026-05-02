package com.gravityduck.enemies;

import com.gravityduck.Enemy;
import com.gravityduck.EnemyManager;
import com.gravityduck.Player;
import java.awt.Graphics2D;

public class FlyChase extends Enemy {
    private float speed = 1.2f;

    public FlyChase(float x, float y) {
        super(x, y, 35, 32);
        maxFrames = 2; // Wings up and down
        animationSpeed = 4;
    }

    @Override
    public void update(Player player) {
        float targetX = player.getPos()[0];
        float targetY = player.getPos()[1];

        float dx = targetX - x;
        float dy = targetY - y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dist > 0) {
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
        if (EnemyManager.flyChaseImg != null) {
            // Frame 0: wings up, Frame 1: wings down. (Top/Bottom row)
            int fx = 0; // Just use first column for now
            int fy = currentFrame * height;
            
            // We can flip the drawing horizontally if moving left
            // For now, FlyChase faces left in the sprite (column 0). 
            // We'll flip it if dx > 0 (which means it's chasing right).
            // But we don't have dx stored. So we'll just draw it.
            g2d.drawImage(EnemyManager.flyChaseImg, (int)x, (int)y, (int)x + width, (int)y + height,
                          fx, fy, fx + width, fy + height, null);
        }
    }
}
