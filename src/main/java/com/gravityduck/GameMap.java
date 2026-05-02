package com.gravityduck;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GameMap {
    private int[][] tile = new int[105][105];
    private BufferedImage[] imgTex = new BufferedImage[105];
    private int currentFrame = 0;
    private int frameDelay = 0;
    private int g_e = 2, x = 0, y = 0;
    private int dest_x, dest_y;
    private int importedPlayer = 0;

    private BufferedImage[][] Img_Egg_Spawn = new BufferedImage[4][4];
    private BufferedImage[] Img_Egg_Pick = new BufferedImage[12];
    private BufferedImage imgPlayerDeath;

    public void loadPlayerAnimation(Player player, SwitchButton swButton) {
        BufferedImage img = TextureLoader.loadImage("GravityDuckJava/res/image/Game/Player.png");
        BufferedImage imgSwitch = TextureLoader.loadImage("GravityDuckJava/res/image/Game/Switch.png");
        swButton.setImgSwitchButton(imgSwitch);

        for (int i = 0; i < 6; i++) {
            int x = Utils.posSprite[i][0], y = Utils.posSprite[i][1];
            int w = Utils.posSprite[i][2], h = Utils.posSprite[i][3];
            BufferedImage crop = TextureLoader.cropImage(img, x, y, w, h);
            player.Img_Player_Run[2][1][i] = crop;
            player.Img_Player_Run[3][0][i] = TextureLoader.rotateLeft(crop);
            player.Img_Player_Run[0][0][i] = TextureLoader.rotate180(crop);
            player.Img_Player_Run[1][1][i] = TextureLoader.rotate180(player.Img_Player_Run[3][0][i]);
            player.Img_Player_Run[0][1][i] = TextureLoader.flipHorizontal(player.Img_Player_Run[0][0][i]);
            player.Img_Player_Run[1][0][i] = TextureLoader.flipVertical(player.Img_Player_Run[1][1][i]);
            player.Img_Player_Run[2][0][i] = TextureLoader.flipHorizontal(crop);
            player.Img_Player_Run[3][1][i] = TextureLoader.flipVertical(player.Img_Player_Run[3][0][i]);
        }

        for (int i = 0; i < 8; i++) {
            int x = Utils.posSprite[i + 6][0], y = Utils.posSprite[i + 6][1];
            int w = Utils.posSprite[i + 6][2], h = Utils.posSprite[i + 6][3];
            BufferedImage crop = TextureLoader.cropImage(img, x, y, w, h);
            player.Img_Player_Spawn[2][1][i] = crop;
            player.Img_Player_Spawn[3][0][i] = TextureLoader.rotateLeft(crop);
            player.Img_Player_Spawn[0][0][i] = TextureLoader.rotate180(crop);
            player.Img_Player_Spawn[1][1][i] = TextureLoader.rotate180(player.Img_Player_Spawn[3][0][i]);
            player.Img_Player_Spawn[0][1][i] = TextureLoader.flipHorizontal(player.Img_Player_Spawn[0][0][i]);
            player.Img_Player_Spawn[1][0][i] = TextureLoader.flipVertical(player.Img_Player_Spawn[1][1][i]);
            player.Img_Player_Spawn[2][0][i] = TextureLoader.flipHorizontal(crop);
            player.Img_Player_Spawn[3][1][i] = TextureLoader.flipVertical(player.Img_Player_Spawn[3][0][i]);
        }

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 2; j++) {
                player.Img_Player_Stand[i][j] = player.Img_Player_Spawn[i][j][7];
            }
        }
        
        player.Img_Player_Death = TextureLoader.loadImage("GravityDuckJava/res/image/Game/Death.png");
    }

    public void reset() {
        importedPlayer = 0;
        frameDelay = 0;
        currentFrame = 0;
    }

    public void loadMap(int level, Player player, SwitchButton swbutton, EnemyManager enemyManager) {
        String filePath = "GravityDuckJava/Maps/" + level + ".txt";
        try {
            Scanner scanner = new Scanner(new File(filePath));
            double s_x = scanner.nextDouble();
            double s_y = scanner.nextDouble();
            double s_gra = scanner.nextDouble();
            double destX = scanner.nextDouble();
            double destY = scanner.nextDouble();
            double destGra = scanner.nextDouble();

            if (importedPlayer == 0) {
                player.init((int) s_x, (int) s_y, (int) s_gra);
                importedPlayer = 1;
            }

            g_e = (int) destGra;
            dest_x = (int) destX;
            dest_y = (int) destY;
            x = (int) destX * 32;
            y = (int) destY * 32;

            player.importEgg((float) destX * 32, (float) destY * 32, (int) destGra);

            for (int i = 2; i < Utils.MAX_Y_NO_PADDING; i++) {
                for (int j = 2; j < Utils.MAX_X_NO_PADDING; j++) {
                    tile[i][j] = scanner.nextInt();
                }
            }

            double numButton = 0;
            if (scanner.hasNextDouble()) {
                numButton = scanner.nextDouble();
            }
            List<SwitchButton.ObjButton> vec = new ArrayList<>();
            for (int i = 0; i < numButton; i++) {
                if (!scanner.hasNextFloat()) break;
                float bx = scanner.nextFloat();
                float by = scanner.nextFloat();
                float bgra = scanner.nextFloat();
                vec.add(new SwitchButton.ObjButton(bx, by, bgra));
            }
            swbutton.importButtons(vec);

            enemyManager.clear();
            
            // Search for "ENEMIES" marker to ignore garbage data at the end of original files
            while (scanner.hasNext()) {
                if (scanner.next().equals("ENEMIES")) {
                    if (scanner.hasNextDouble()) {
                        double numEnemies = scanner.nextDouble();
                        for (int i = 0; i < numEnemies; i++) {
                            if (!scanner.hasNextInt()) break;
                            int type = scanner.nextInt();
                            float ex = scanner.nextFloat();
                            float ey = scanner.nextFloat();
                            int arg1 = scanner.nextInt();
                            int arg2 = scanner.nextInt();
                            enemyManager.addEnemy(type, ex, ey, arg1, arg2);
                        }
                    }
                    break;
                }
            }

            scanner.close();
        } catch (FileNotFoundException e) {
            System.err.println("Failed Open Map: " + filePath);
        }
    }

    public void pickEgg(Graphics2D g2d, Player player) {
        if (player.checkPicked()) {
            if (currentFrame >= 0 && currentFrame < 4 && Img_Egg_Pick[currentFrame] != null) {
                g2d.drawImage(Img_Egg_Pick[currentFrame], x - 16, y - 16, 64, 64, null);
            }
        }
    }

    public void update(Player player) {
        if (!player.checkPicked()) return;
        frameDelay++;
        if (frameDelay >= 4) {
            currentFrame++;
            frameDelay = 0;
            if (currentFrame > 4) {
                player.setPicked(false);
                player.setPickedSuccess();
                currentFrame = 0;
            }
        }
    }

    public void loadEggAnimation() {
        BufferedImage img = TextureLoader.loadImage("GravityDuckJava/res/image/Game/Egg.png");
        for (int i = 0; i < 2; i++) {
            int x = Utils.posEgg[i][0], y = Utils.posEgg[i][1];
            int w = Utils.posEgg[i][2], h = Utils.posEgg[i][3];
            Img_Egg_Spawn[2][i] = TextureLoader.cropImage(img, x, y, w, h);
        }
        for (int i = 2; i < 6; i++) {
            int x = Utils.posEgg[i][0], y = Utils.posEgg[i][1];
            int w = Utils.posEgg[i][2], h = Utils.posEgg[i][3];
            Img_Egg_Pick[i - 2] = TextureLoader.cropImage(img, x, y, w, h);
        }
        Img_Egg_Spawn[0][0] = TextureLoader.rotate180(Img_Egg_Spawn[2][0]);
        Img_Egg_Spawn[0][1] = TextureLoader.rotate180(Img_Egg_Spawn[2][1]);
        Img_Egg_Spawn[1][0] = TextureLoader.rotateLeft(Img_Egg_Spawn[2][0]);
        Img_Egg_Spawn[1][1] = TextureLoader.rotateLeft(Img_Egg_Spawn[2][1]);
    }

    public void spawnEgg(Graphics2D g2d, Player player, int status) {
        if (status == 1) {
            if (Img_Egg_Spawn[g_e][0] != null) {
                g2d.drawImage(Img_Egg_Spawn[g_e][0], x, y, 32, 32, null);
            }
        } else {
            if (Img_Egg_Spawn[g_e][1] != null) {
                g2d.drawImage(Img_Egg_Spawn[g_e][1], x, y, 32, 32, null);
            }
        }
    }

    public void loadTiles() {
        BufferedImage img = TextureLoader.loadImage("GravityDuckJava/res/image/Game/Tiles.png");
        for (int i = 0; i < Utils.TILE_MAX; i++) {
            int x = (i % 11) * Utils.TILE_SIZE;
            int y = (i / 11) * Utils.TILE_SIZE;
            imgTex[i] = TextureLoader.cropImage(img, x, y, Utils.TILE_SIZE, Utils.TILE_SIZE);
        }
    }

    public void drawMap(Graphics2D g2d) {
        for (int i = 2; i < Utils.MAX_Y_NO_PADDING; i++) {
            for (int j = 2; j < Utils.MAX_X_NO_PADDING; j++) {
                if (tile[i][j] == -1) continue;
                int dstX = (j - 2) * Utils.TILE_SIZE;
                int dstY = (i - 2) * Utils.TILE_SIZE;
                if (imgTex[tile[i][j]] != null) {
                    g2d.drawImage(imgTex[tile[i][j]], dstX, dstY, Utils.TILE_SIZE, Utils.TILE_SIZE, null);
                }
            }
        }
        for (int i = 2; i < Utils.MAX_Y_NO_PADDING; i++) {
            for (int j = 2; j < Utils.MAX_X_NO_PADDING; j++) {
                if (tile[i][j] == -1) Utils.Mapp[i - 2][j - 2] = Utils.CL_TILE_NOTHING;
                else Utils.Mapp[i - 2][j - 2] = Utils.Tile_Mapping[tile[i][j]];
            }
        }
        Utils.Mapp[dest_y][dest_x] = Utils.CL_TILE_DEST;
    }
}
