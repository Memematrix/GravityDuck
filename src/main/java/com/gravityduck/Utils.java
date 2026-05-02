package com.gravityduck;

public class Utils {
    public static final int WIDTH = 640;
    public static final int HEIGHT = 480;
    public static final int INTERVAL = 25;
    public static final int MAX_X = 24;
    public static final int MAX_Y = 19;
    public static final int MAX_X_NO_PADDING = 22;
    public static final int MAX_Y_NO_PADDING = 17;
    public static final float RADIAN = 57.2958f;
    public static final float MAX_VELOCITY = 13.0f;
    public static final int MENU_BG_MAX_OFFSET = 128;
    public static final int PLAYER_SIZE = 30;
    public static final int PLAYER_SIZE_HALF = 16;
    public static final int TILE_SIZE = 32;
    public static final float PLAYER_SPEED = 5.5f;
    public static final int TILE_SIZE_HALF = 16;
    public static final int PLAY_SIZE_TRAP = 28;
    public static final int TILE_MAX = 44;
    public static final int SWITCH_MAX = 10;
    public static final int SWITCH_SIZE = 20;
    public static final int ANIMATION_FRAMES_SPAWN = 7;
    public static final int TARGET_FPS = 40;
    public static final int FRAME_DELAY = 1000 / TARGET_FPS;

    public static int[][] Mapp = new int[MAX_Y][MAX_X];
    public static boolean isSpawning = true;

    public enum GameState { MENU, TRANSITION_OUT, LOADING, TRANSITION_IN, PLAYING }

    public static final int CL_TILE_WALL = 0;
    public static final int CL_TILE_NOTHING = 1;
    public static final int CL_TILE_TRAP = 2;
    public static final int CL_TILE_DEST = 3;

    public static final int[] Tile_Mapping = {
        CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL,
        CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL,
        CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL,
        CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL,
        CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL, CL_TILE_WALL,
        CL_TILE_TRAP, CL_TILE_TRAP, CL_TILE_TRAP, CL_TILE_TRAP
    };

    public static final int[][] posSprite = {
        {0, 0, 32, 32},
        {32, 0, 32, 32},
        {64, 0, 32, 32},
        {96, 0, 32, 32},
        {128, 0, 32, 32},
        {160, 0, 32, 32},
        {192, 0, 32, 32},
        {0, 32, 32, 32},
        {32, 32, 32, 32},
        {64, 32, 32, 32},
        {96, 32, 32, 32},
        {128, 32, 32, 32},
        {160, 32, 32, 32},
        {192, 32, 32, 32}
    };

    public static final int[][] posEgg = {
        {0, 0, 32, 32},
        {0, 32, 32, 32},
        {32, 0, 64, 64},
        {96, 0, 64, 64},
        {160, 0, 64, 64},
        {224, 0, 64, 64}
    };
    
    public static class Rect {
        public float left, right, bottom, top;
        public Rect(float left, float right, float bottom, float top) {
            this.left = left;
            this.right = right;
            this.bottom = bottom;
            this.top = top;
        }
    }
}
