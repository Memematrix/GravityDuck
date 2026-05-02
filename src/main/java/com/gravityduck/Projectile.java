package com.gravityduck;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Color;

public class Projectile {
    private float x, y, vx, vy;
    public boolean dead = false;

    public Projectile(float x, float y, float vx, float vy) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
    }

    public void update(Player player) {
        x += vx;
        y += vy;

        int tileX = (int) x / Utils.TILE_SIZE;
        int tileY = (int) y / Utils.TILE_SIZE;
        if (tileX < 0 || tileX >= Utils.MAX_X_NO_PADDING || tileY < 0 || tileY >= Utils.MAX_Y_NO_PADDING) {
            dead = true;
            return;
        }

        if (Utils.Mapp[tileY][tileX] == Utils.CL_TILE_WALL || Utils.Mapp[tileY][tileX] == Utils.CL_TILE_TRAP) {
            dead = true;
        }
    }

    public void render(Graphics2D g2d) {
        g2d.setColor(Color.ORANGE);
        g2d.fillOval((int)x, (int)y, 8, 8);
    }

    public Rectangle getHitbox() {
        return new Rectangle((int) x, (int) y, 8, 8);
    }

    public boolean isDead() {
        return dead;
    }
}
