package com.gravityduck.enemies;

import com.gravityduck.Enemy;
import com.gravityduck.EnemyManager;
import com.gravityduck.Player;
import com.gravityduck.Projectile;
import java.awt.Graphics2D;

public class Shooter extends Enemy {
    private int shootTimer = 0;
    private int shootInterval = 80;
    private int direction; // 0=up, 1=right, 2=down, 3=left
    private EnemyManager manager;
    private boolean isShootingAnim = false;

    public Shooter(float x, float y, int direction, EnemyManager manager) {
        super(x, y, 26, 32);
        this.direction = direction;
        this.manager = manager;
        maxFrames = 4;
        animationSpeed = 4; // Fast animation when shooting
        currentFrame = 0;
    }

    @Override
    public void update(Player player) {
        shootTimer++;
        if (shootTimer >= shootInterval) {
            shootTimer = 0;
            float px = x;
            float py = y;
            float vx = 0, vy = 0;
            if (direction == 0) { vy = -3f; px += 12; }
            else if (direction == 1) { vx = 3f; py += 12; px += 32; }
            else if (direction == 2) { vy = 3f; px += 12; py += 32; }
            else if (direction == 3) { vx = -3f; py += 12; }
            
            manager.addProjectile(new Projectile(px, py, vx, vy));
            
            // Trigger shoot animation
            isShootingAnim = true;
            currentFrame = 1;
            animationTimer = 0;
        }
        
        if (isShootingAnim) {
            animationTimer++;
            if (animationTimer >= animationSpeed) {
                animationTimer = 0;
                currentFrame++;
                if (currentFrame >= maxFrames) {
                    currentFrame = 0;
                    isShootingAnim = false;
                }
            }
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        if (EnemyManager.shooterImg != null) {
            int fx = currentFrame * width;
            int fy = 0;

            java.awt.geom.AffineTransform old = g2d.getTransform();
            
            // Move to center of shooter
            g2d.translate(x + width / 2.0, y + height / 2.0);
            
            // Rotate based on direction
            // Default sprite faces LEFT.
            if (direction == 0) {
                g2d.rotate(Math.PI / 2); // Point UP
            } else if (direction == 2) {
                g2d.rotate(-Math.PI / 2); // Point DOWN
            } else if (direction == 1) {
                g2d.scale(-1, 1); // Flip horizontally for Right
            }
            // direction == 3 is Left, default sprite faces left, so do nothing.
            
            g2d.drawImage(EnemyManager.shooterImg, -width / 2, -height / 2, width / 2, height / 2,
                          fx, fy, fx + width, fy + height, null);
                          
            g2d.setTransform(old);
        }
    }
}
