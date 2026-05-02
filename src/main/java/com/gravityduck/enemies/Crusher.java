package com.gravityduck.enemies;

import com.gravityduck.Enemy;
import com.gravityduck.EnemyManager;
import com.gravityduck.Player;
import com.gravityduck.Utils;
import java.awt.Graphics2D;

public class Crusher extends Enemy {
    private float startY;
    private float fallSpeed = 8.0f;
    private float returnSpeed = 1.0f;
    private int state = 0; // 0 = waiting, 1 = falling, 2 = returning
    private int waitTimer = 0;

    public Crusher(float x, float y) {
        super(x, y, 64, 64);
        this.startY = y;
        maxFrames = 3;
    }

    private boolean isSolid(int tile) {
        return tile == Utils.CL_TILE_WALL || tile == Utils.CL_TILE_TRAP;
    }

    @Override
    public void update(Player player) {
        if (state == 0) {
            float px = player.getPos()[0];
            if (px + Utils.PLAYER_SIZE > x && px < x + width) {
                state = 1;
            }
        } else if (state == 1) {
            y += fallSpeed;
            int tileX1 = (int) x / Utils.TILE_SIZE;
            int tileX2 = (int) (x + width - 1) / Utils.TILE_SIZE;
            int tileY2 = (int) (y + height) / Utils.TILE_SIZE;

            if (tileY2 >= Utils.MAX_Y_NO_PADDING || isSolid(Utils.Mapp[tileY2][tileX1]) || isSolid(Utils.Mapp[tileY2][tileX2])) {
                y = tileY2 * Utils.TILE_SIZE - height;
                state = 2;
                waitTimer = 0;
            }
        } else if (state == 2) {
            waitTimer++;
            if (waitTimer > 30) {
                y -= returnSpeed;
                if (y <= startY) {
                    y = startY;
                    state = 0;
                }
            }
        }
    }

    @Override
    public void render(Graphics2D g2d) {
        if (EnemyManager.crusherImg != null) {
            int frameWidth = 64;
            // Frame 0: Waiting, Frame 1: Falling, Frame 2: Returning
            int fx = state * frameWidth;
            g2d.drawImage(EnemyManager.crusherImg, (int)x, (int)y, (int)x + width, (int)y + height,
                          fx, 0, fx + frameWidth, 64, null);
        }
    }
}
