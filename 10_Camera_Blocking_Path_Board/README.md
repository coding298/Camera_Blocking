# 10. Camera Blocking Path Board

## Overview
**Camera Blocking Path Board** is an overhead stage-blocking planner built with **Java Swing**. Directors and cinematographers can plot dolly or Steadicam waypoints around stationary actors on a scaled floor grid and replay the camera movement.

*This project was created using **IBM BOB**.*

## Features
- **Top-Down Stage Grid**: Displays a 40px floor grid with stationary actor icons and a central prop table.
- **Click-to-Plot Waypoints**: Click anywhere on the stage floor to place sequential camera path nodes (`P1`, `P2`, ...).
- **Animated Camera Replay**: Steps the `CAM` marker along the plotted trajectory so you can visualize blocking flow.
- **Instant Reset**: Clear the route anytime to test alternative camera setups.

## How to Run
1. Ensure JDK 11 or newer is installed.
2. Compile and run:
   ```bash
   javac CameraBlockingBoard.java
   java CameraBlockingBoard
   ```
