package com.gravityduck;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class SwitchButton {
    public static class ObjButton {
        public float x, y, gra;
        public ObjButton(float x, float y, float gra) {
            this.x = x;
            this.y = y;
            this.gra = gra;
        }
    }

    private List<ObjButton> allSwButton = new ArrayList<>();
    private boolean[] check = new boolean[100];
    private float rotationAngle = 0.0f;
    private float rotationSpeed = 5.0f; // Guessing speed since it wasn't specified in SwitchButton.hpp explicitly, probably small constant.
    private BufferedImage imgSwitchButton;
    private AudioPlayer audio;

    public SwitchButton(AudioPlayer audio) {
        this.audio = audio;
    }

    public void setImgSwitchButton(BufferedImage img) {
        this.imgSwitchButton = img;
    }

    public void importButtons(List<ObjButton> vt) {
        allSwButton.clear();
        allSwButton.addAll(vt);
        check = new boolean[allSwButton.size() + 10]; // Ensure enough space
    }

    public void spawn(Graphics2D g2d) {
        rotationAngle += rotationSpeed;
        if (rotationAngle >= 360.0f) rotationAngle -= 360.0f;

        for (ObjButton button : allSwButton) {
            if (button.x == 0 && button.y == 0) continue;
            
            if (imgSwitchButton != null) {
                AffineTransform oldTransform = g2d.getTransform();
                
                int dstX = (int) button.x;
                int dstY = (int) button.y;
                int centerOffsetX = 24;
                int centerOffsetY = 24;

                g2d.translate(dstX + centerOffsetX, dstY + centerOffsetY);
                g2d.rotate(Math.toRadians(rotationAngle));
                g2d.translate(-centerOffsetX, -centerOffsetY);
                
                g2d.drawImage(imgSwitchButton, 0, 0, 48, 48, null);
                
                g2d.setTransform(oldTransform);
            }
        }
    }

    public void checkCollision(Player player) {
        float[] posPlayer = player.getPos();
        int s_x = (int) posPlayer[0];
        int s_y = (int) posPlayer[1];

        if (player.checkTouch()) {
            for (int i = 0; i < allSwButton.size(); i++) {
                check[i] = false;
            }
        }

        int i = 0;
        boolean aud = false;

        for (ObjButton button : allSwButton) {
            if (button.x == 0 && button.y == 0) {
                i++;
                continue;
            }

            int player_cx = s_x + Utils.PLAYER_SIZE / 2;
            int player_cy = s_y + Utils.PLAYER_SIZE / 2;
            int button_cx = (int) button.x + 24;
            int button_cy = (int) button.y + 24;

            int dx = player_cx - button_cx;
            int dy = player_cy - button_cy;
            float distance = (float) Math.sqrt(dx * dx + dy * dy);

            if (distance < 10) {
                if (check[i]) {
                    i++;
                    continue;
                }
                aud = true;
                if (player.getGravity() == 0) player.updateGravity(3);
                else if (player.getGravity() == 1) player.updateGravity(0);
                else if (player.getGravity() == 3) player.updateGravity(2);
                else if (player.getGravity() == 2) player.updateGravity(1);
                
                if (player.checkTouch()) player.updateTouch(false);
                
                for (int j = 0; j < allSwButton.size(); j++) {
                    check[j] = false;
                }
                check[i] = true;
            }
            i++;
        }

        if (aud && audio != null) {
            audio.playOneTime("touch");
        }
    }
}
