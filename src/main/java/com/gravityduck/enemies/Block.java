package com.gravityduck.enemies;

import com.gravityduck.Enemy;
import com.gravityduck.EnemyManager;
import com.gravityduck.Player;
import java.awt.Graphics2D;

public class Block extends Enemy {
    private float startX, startY;
    private float endX, endY;
    private boolean movingToEnd = true;
    private float speed = 2.0f;

    public Block(float startX, float startY, float endX, float endY) {
        super(startX, startY, 32, 32);
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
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
    }

    @Override
    public void render(Graphics2D g2d) {
        if (EnemyManager.blockImg != null) {
            g2d.drawImage(EnemyManager.blockImg, (int)x, (int)y, width, height, null);
        }
    }
}
