package com.gravityduck;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.gravityduck.enemies.*;

public class EnemyManager {
    private List<Enemy> enemies;
    private List<Projectile> projectiles;
    
    // Textures
    public static BufferedImage wormImg;
    public static BufferedImage shooterImg;
    public static BufferedImage flyImg;
    public static BufferedImage flyChaseImg;
    public static BufferedImage blockImg;
    public static BufferedImage crusherImg;

    public EnemyManager() {
        enemies = new ArrayList<>();
        projectiles = new ArrayList<>();
    }

    public void loadTextures() {
        if (wormImg == null) {
            wormImg = TextureLoader.loadImage("GravityDuckJava/res/image/Enemies/Worm.png");
            shooterImg = TextureLoader.loadImage("GravityDuckJava/res/image/Enemies/Shooter.png");
            flyImg = TextureLoader.loadImage("GravityDuckJava/res/image/Enemies/Fly.png");
            flyChaseImg = TextureLoader.loadImage("GravityDuckJava/res/image/Enemies/Fly_Chase.png");
            blockImg = TextureLoader.loadImage("GravityDuckJava/res/image/Enemies/Block.png");
            crusherImg = TextureLoader.loadImage("GravityDuckJava/res/image/Enemies/Crusher.png");
        }
    }

    public void addEnemy(int type, float x, float y, int arg1, int arg2) {
        switch (type) {
            case 1: enemies.add(new Worm(x, y, this)); break;
            case 2: enemies.add(new Shooter(x, y, arg1, this)); break;
            case 3: enemies.add(new Fly(x, y, arg1, arg2)); break;
            case 4: enemies.add(new FlyChase(x, y)); break;
            case 5: enemies.add(new Block(x, y, arg1, arg2)); break;
            case 6: enemies.add(new Crusher(x, y)); break;
        }
    }

    public void addProjectile(Projectile p) {
        projectiles.add(p);
    }

    public void clear() {
        enemies.clear();
        projectiles.clear();
    }

    public void update(Player player) {
        if (!player.checkLive()) return;
        
        Rectangle playerRect = new Rectangle((int)player.getPos()[0], (int)player.getPos()[1], Utils.PLAYER_SIZE, Utils.PLAYER_SIZE);

        for (Enemy e : enemies) {
            e.update(player);
            if (!e.isDead() && e.getHitbox().intersects(playerRect)) {
                player.kill();
            }
        }
        
        Iterator<Projectile> it = projectiles.iterator();
        while (it.hasNext()) {
            Projectile p = it.next();
            p.update(player);
            if (p.isDead()) {
                it.remove();
            } else if (p.getHitbox().intersects(playerRect)) {
                player.kill();
                it.remove();
            }
        }
    }

    public void render(Graphics2D g2d) {
        for (Enemy e : enemies) {
            e.render(g2d);
        }
        for (Projectile p : projectiles) {
            p.render(g2d);
        }
    }
}
