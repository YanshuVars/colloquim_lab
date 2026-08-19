#include "raylib.h"
#include "my_vector.h"
#include <cmath>

int numDisks = 3, currentMove = 0, totalMoves = 0;
bool started = false, finished = false, animating = false, selecting = true, calcOnly = false;
bool inputting = false;
int customDisks = 0;
MyVector<MyVector<int>> rods(3);
MyVector<MyPair<int,int>> moveList;

struct AnimDisk { int diskNum, phase, toRod; float x, y, targetX, destY; } anim;

void drawDisk(int diskNum, float cx, float y) {
    int w = 30 + diskNum * 22;
    float x = cx - w / 2.0f;
    DrawRectangle((int)x, (int)y, w, 22, LIGHTGRAY);
    DrawRectangleLines((int)x, (int)y, w, 22, BLACK);
    const char* s = TextFormat("%d", diskNum);
    DrawText(s, (int)(cx - MeasureText(s, 14) / 2), (int)(y + 4), 14, BLACK);
}

void drawScene() {
    ClearBackground(RED);
    DrawText("TOWER OF HANOI", 450 - MeasureText("TOWER OF HANOI", 28) / 2, 20, 28, BLACK);
    const char* lbl[] = { "A", "B", "C" };
    int rx[] = { 200, 450, 700 };
    for (int i = 0; i < 3; i++) {
        DrawText(lbl[i], rx[i] - MeasureText(lbl[i], 20) / 2, 120, 20, BLACK);
        DrawRectangle(rx[i] - 4, 150, 8, 280, BLACK);
        DrawRectangle(rx[i] - 80, 430, 160, 10, BLACK);
        for (int j = 0; j < rods[i].size(); j++) {
            if (animating && i == anim.toRod && j == rods[i].size() - 1) continue;
            drawDisk(rods[i][j], rx[i], 408 - j * 22);
        }
    }
    if (animating) drawDisk(anim.diskNum, anim.x, anim.y);
    const char* mt = TextFormat("Moves: %d / %d", currentMove, totalMoves);
    DrawText(mt, 450 - MeasureText(mt, 22) / 2, 480, 22, BLACK);
}

void hanoi(int n, int src, int aux, int dst) {
    if (n == 0) return;
    hanoi(n - 1, src, dst, aux);
    moveList.push_back({src, dst});
    hanoi(n - 1, aux, src, dst);
}

void resetSim() {
    for(int i=0; i<3; i++) rods[i].clear();
    for (int d = numDisks; d >= 1; d--) rods[0].push_back(d);
    moveList.clear();
    hanoi(numDisks, 0, 1, 2);
    totalMoves = moveList.size();
    currentMove = 0;
    started = finished = animating = false;
}

void startNext() {
    if (currentMove >= moveList.size()) { finished = true; return; }
    int f = moveList[currentMove].first, t = moveList[currentMove].second;
    int rx[] = { 200, 450, 700 };
    anim.diskNum = rods[f].back();
    rods[f].pop_back();
    rods[t].push_back(anim.diskNum);
    anim.toRod = t;
    anim.x = rx[f];
    anim.y = 408 - rods[f].size() * 22;
    anim.targetX = rx[t];
    anim.destY = 408 - (rods[t].size() - 1) * 22;
    anim.phase = 0;
    animating = true;
    currentMove++;
}

void updateAnim() {
    if (!animating) return;
    if (anim.phase == 0) {
        if ((anim.y -= 5) <= 100) { anim.y = 100; anim.phase = 1; }
    } else if (anim.phase == 1) {
        if (anim.x < anim.targetX) {
            anim.x += 5.0f;
            if (anim.x > anim.targetX) anim.x = anim.targetX;
        } else {
            anim.x -= 5.0f;
            if (anim.x < anim.targetX) anim.x = anim.targetX;
        }
        if (fabs(anim.x - anim.targetX) < 1.0f) anim.phase = 2;
    } else if (anim.phase == 2) {
        if ((anim.y += 5) >= anim.destY) { anim.y = anim.destY; animating = false; }
    }
}

void drawSel() {
    ClearBackground(WHITE);
    DrawText("TOWER OF HANOI", 450 - MeasureText("TOWER OF HANOI", 32) / 2, 80, 32, BLACK);
    if (inputting) {
        DrawText("Enter Custom Number of Disks (Max 64):", 450 - MeasureText("Enter Custom Number of Disks (Max 64):", 22) / 2, 200, 22, BLACK);
        const char* inp = TextFormat("%d", customDisks);
        DrawText(inp, 450 - MeasureText(inp, 40) / 2, 260, 40, BLACK);
        DrawText("Press ENTER to calculate, BACKSPACE to delete", 450 - MeasureText("Press ENTER to calculate, BACKSPACE to delete", 18) / 2, 350, 18, BLACK);
    } else {
        DrawText("Select number of disks:", 450 - MeasureText("Select number of disks:", 22) / 2, 200, 22, BLACK);
        for (int i = 1; i <= 8; i++) {
            int bx = 100 + (i - 1) * 90, by = 270;
            DrawRectangle(bx, by, 70, 70, LIGHTGRAY);
            DrawRectangleLines(bx, by, 70, 70, BLACK);
            const char* l = TextFormat("%d", i);
            DrawText(l, bx + 35 - MeasureText(l, 28) / 2, by + 18, 28, BLACK);
        }
        DrawText("Press C to calculate for a custom BIG number", 450 - MeasureText("Press C to calculate for a custom BIG number", 20) / 2, 380, 20, BLACK);
    }
}

int main() {
    InitWindow(900, 600, "Tower of Hanoi - Algo Lab");
    SetTargetFPS(60);
    bool paused = false;
    while (!WindowShouldClose()) {
        if (IsKeyPressed(KEY_ESCAPE)) break;
        if (selecting) {
            if (!inputting) {
                for (int i = 0; i < 8; i++) {
                    if (IsKeyPressed(KEY_ONE + i)) {
                        numDisks = i + 1; selecting = false; calcOnly = false; resetSim();
                    }
                }
                if (IsKeyPressed(KEY_C)) {
                    inputting = true; customDisks = 0;
                }
            } else {
                for (int i = 0; i <= 9; i++) {
                    if (IsKeyPressed(KEY_ZERO + i)) {
                        if (customDisks < 10) customDisks = customDisks * 10 + i;
                    }
                }
                if (IsKeyPressed(KEY_BACKSPACE)) customDisks /= 10;
                if (IsKeyPressed(KEY_ENTER) && customDisks > 0) {
                    numDisks = customDisks > 64 ? 64 : customDisks;
                    selecting = false; calcOnly = true; inputting = false;
                }
            }
            BeginDrawing(); drawSel(); EndDrawing();
            continue;
        }
        if (calcOnly) {
            if (IsKeyPressed(KEY_R)) selecting = true;
            BeginDrawing();
            ClearBackground(WHITE);
            const char* t = TextFormat("Custom Disks: %d", numDisks);
            DrawText(t, 450 - MeasureText(t, 28) / 2, 150, 28, BLACK);
            unsigned long long moves = (numDisks >= 64) ? 18446744073709551615ULL : (1ULL << numDisks) - 1;
            const char* ans = TextFormat("Moves: %llu", moves);
            DrawText(ans, 450 - MeasureText(ans, 40) / 2, 280, 40, BLACK);
            DrawText("Press R to return", 450 - MeasureText("Press R to return", 20) / 2, 450, 20, BLACK);
            EndDrawing();
            continue;
        }
        if (IsKeyPressed(KEY_SPACE) && !finished) { started = !started; paused = !started; }
        if (IsKeyPressed(KEY_R)) { selecting = true; started = finished = paused = false; }
        if (started && !finished && !paused) {
            if (animating) updateAnim();
            else startNext();
        }
        BeginDrawing(); drawScene(); EndDrawing();
    }
    CloseWindow();
    return 0;
}
