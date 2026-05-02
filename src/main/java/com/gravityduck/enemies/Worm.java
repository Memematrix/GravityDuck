package com.gravityduck.enemies;

import com.gravityduck.Enemy;
import com.gravityduck.EnemyManager;
import com.gravityduck.Player;
import com.gravityduck.Utils;
import java.awt.Graphics2D;

public class Worm extends Enemy {
    private int direction = 1;
    private float speed = 1.5f;

    public Worm(float x, float y, EnemyManager manager) {
        super(x, y, 32, 32);
        maxFrames = 2; // Only cycle the top 2 frames
        animationSpeed = 8;
    }

    private boolean isSolid(int tile) {
        return tile == Utils.CL_TILE_WALL || tile == Utils.CL_TILE_TRAP;
    }

    @Override
    public void update(Player player) {
        x += speed * direction;
        
        int tileX1 = (int) x / Utils.TILE_SIZE;
        int tileX2 = (int) (x + width - 1) / Utils.TILE_SIZE;
        int tileY1 = (int) y / Utils.TILE_SIZE;
        int tileY2 = (int) (y + height - 1) / Utils.TILE_SIZE;

        if (direction == 1) {
            boolean wallInFront = tileX2 >= Utils.MAX_X_NO_PADDING || isSolid(Utils.Mapp[tileY1][tileX2]) || isSolid(Utils.Mapp[tileY2][tileX2]);
            boolean ledgeInFront = false;
            if (tileY2 + 1 < Utils.MAX_Y_NO_PADDING && !isSolid(Utils.Mapp[tileY2 + 1][tileX2])) {
                ledgeInFront = true;
            }
            if (wallInFront || ledgeInFront) {
                direction = -1;
            }
        } else {
            boolean wallInFront = tileX1 < 0 || isSolid(Utils.Mapp[tileY1][tileX1]) || isSolid(Utils.Mapp[tileY2][tileX1]);
            boolean ledgeInFront = false;
            if (tileY2 + 1 < Utils.MAX_Y_NO_PADDING && !isSolid(Utils.Mapp[tileY2 + 1][tileX1])) {
                ledgeInFront = true;
            }
            if (wallInFront || ledgeInFront) {
                direction = 1;
            }
        }

        animationTimer++;
        if (animationTimer >= animationSpeed) {
            animationTimer = 0;
            currentFrame = (currentFrame + 1) % maxFrames;
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        if (EnemyManager.wormImg != null) {
            int columns = 2;
            int fx = (currentFrame % columns) * width;
            int fy = 0; // Only use top row for crawling
            
            // If going left, draw flipped
            if (direction == -1) {
                g2d.drawImage(EnemyManager.wormImg, (int)x + width, (int)y, (int)x, (int)y + height,
                              fx, fy, fx + width, fy + height, null);
            } else {
                g2d.drawImage(EnemyManager.wormImg, (int)x, (int)y, (int)x + width, (int)y + height,
                              fx, fy, fx + width, fy + height, null);
            }
        }
    }
}
