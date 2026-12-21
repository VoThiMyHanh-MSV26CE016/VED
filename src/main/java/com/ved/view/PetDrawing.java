package com.ved.view;

import com.ved.model.PetMood;
import com.ved.model.PetType;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import javax.swing.JComponent;
import javax.swing.Timer;

/**
 * Draws the whole pet (one of the 12 zodiac animals, sitting) with Graphics2D and animates it
 * with a Swing Timer: it breathes, blinks and wags its tail. Its face and pose change with the mood.
 * Most animals share the same body; the colors, ears, horns, nose, tail and marks differ.
 *
 * Everything is drawn on a 200 x 220 "design" grid, then scaled to the real size,
 * so the pet looks the same in a small or a big window.
 */
public class PetDrawing extends JComponent {

    private static final int DESIGN_WIDTH = 200;
    private static final int DESIGN_HEIGHT = 220;
    private static final int FRAME_MS = 40; // 25 frames per second

    private static final Color PINK = new Color(0xFF8A80);
    private static final Color LINE = new Color(0x5D4037);
    private static final Color BLACK = new Color(0x37474F);
    private static final Color RED = new Color(0xE53935);
    private static final Color ORANGE = new Color(0xFFA000);
    private static final Color HORN = new Color(0xEFE6D8);

    // Colors of the current animal (set in setType)
    private Color fur;
    private Color furDark;
    private Color belly;

    private PetType type = PetType.CAT;
    private PetMood mood = PetMood.HAPPY;
    private double phase = 0;        // grows every frame; sin(phase) gives smooth movement
    private final Timer animationTimer;

    public PetDrawing() {
        setPreferredSize(new Dimension(280, 300));
        setType(PetType.CAT);
        animationTimer = new Timer(FRAME_MS, e -> {
            phase += 0.08;
            if (isShowing()) {
                repaint(); // only draw again when the page is on screen
            }
        });
        animationTimer.start();
    }

    public void setType(PetType type) {
        this.type = type;
        switch (type) {
            case RAT:
                setColors(0xCFD8DC, 0x90A4AE, 0xFAFAFA);
                break;
            case OX:
                setColors(0x78909C, 0x455A64, 0xB0BEC5);
                break;
            case TIGER:
                setColors(0xFFA726, 0xEF6C00, 0xFFF8E1);
                break;
            case DRAGON:
                setColors(0x66BB6A, 0x2E7D32, 0xFFF59D);
                break;
            case SNAKE:
                setColors(0x9CCC65, 0x558B2F, 0xFFF9C4);
                break;
            case HORSE:
                setColors(0xC68B59, 0x6D4C41, 0xEFD9C3);
                break;
            case GOAT:
                setColors(0xF5F5F5, 0xBDBDBD, 0xFFFFFF);
                break;
            case MONKEY:
                setColors(0x8D6E63, 0x5D4037, 0xFFCCBC);
                break;
            case ROOSTER:
                setColors(0xFFCC80, 0xE65100, 0xFFF3E0);
                break;
            case DOG:
                setColors(0xD7B48A, 0x8D6E63, 0xFFF8E1);
                break;
            case PIG:
                setColors(0xF8BBD0, 0xF06292, 0xFCE4EC);
                break;
            default: // CAT
                setColors(0xFFB74D, 0xF57C00, 0xFFF3E0);
                break;
        }
        repaint();
    }

    private void setColors(int furRgb, int furDarkRgb, int bellyRgb) {
        fur = new Color(furRgb);
        furDark = new Color(furDarkRgb);
        belly = new Color(bellyRgb);
    }

    public void setMood(PetMood mood) {
        this.mood = mood;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Scale the 200 x 220 design grid to fit the component, centered
        double scale = Math.min(getWidth() / (double) DESIGN_WIDTH,
                getHeight() / (double) DESIGN_HEIGHT);
        g2.translate((getWidth() - DESIGN_WIDTH * scale) / 2,
                (getHeight() - DESIGN_HEIGHT * scale) / 2);
        g2.scale(scale, scale);

        boolean sleepy = (mood == PetMood.SLEEPY);
        boolean sad = (mood == PetMood.SAD);

        // How much the body moves up and down: happy pets bounce, sad pets barely move
        double bounce;
        if (mood == PetMood.HAPPY) {
            bounce = Math.abs(Math.sin(phase * 1.5)) * -6;
        } else if (sad) {
            bounce = 0;
        } else {
            bounce = Math.sin(phase) * 1.5; // calm breathing
        }
        // Tail angle: fast wag when happy, slow when okay, still when sad or sleeping
        double wag = (sad || sleepy) ? 0 : Math.sin(phase * (mood == PetMood.HAPPY ? 3 : 1.2)) * 18;

        drawShadow(g2, bounce);
        drawTail(g2, bounce, wag, sad || sleepy);
        if (type == PetType.SNAKE) {
            drawCoils(g2, bounce);
        } else {
            drawBody(g2, bounce);
        }
        drawHead(g2, bounce, sad);
        drawFace(g2, bounce);
        drawExtras(g2);
        g2.dispose();
    }

    private void drawShadow(Graphics2D g2, double bounce) {
        int shrink = (int) (-bounce); // the shadow gets smaller when the pet jumps
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillOval(45 + shrink, 200, 110 - shrink * 2, 14);
    }

    private void drawTail(Graphics2D g2, double bounce, double wag, boolean down) {
        g2.setColor(furDark);
        g2.setStroke(new BasicStroke(14, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (type) {
            case RAT: { // long thin pink tail
                double endX = down ? 192 : 185 + wag * 0.3;
                double endY = down ? 205 : 150 + wag * 0.8;
                g2.setColor(PINK);
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(132, 190 + bounce, 195, 200 + bounce, endX, endY + bounce));
                break;
            }
            case OX: { // thin tail with a tuft at the end
                double endX = down ? 178 : 172 + wag * 0.5;
                double endY = down ? 200 : 145 + wag * 0.5;
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(135, 180 + bounce, 178, 188 + bounce, endX, endY + bounce));
                g2.fillOval((int) endX - 7, (int) (endY + bounce) - 9, 14, 18);
                break;
            }
            case TIGER: { // long tail with black stripes (a dashed line on top)
                QuadCurve2D tail = longTail(bounce, wag, down);
                g2.draw(tail);
                g2.setColor(BLACK);
                g2.setStroke(new BasicStroke(14, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND,
                        10, new float[]{5, 11}, 0));
                g2.draw(tail);
                break;
            }
            case DRAGON: { // thick tail with orange spikes
                double endX = down ? 190 : 182 + wag * 0.4;
                double endY = down ? 200 : 125 + wag * 0.6;
                QuadCurve2D tail = new QuadCurve2D.Double(128, 182 + bounce, 198, 188 + bounce,
                        endX, endY + bounce);
                g2.setColor(fur);
                g2.setStroke(new BasicStroke(18, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(tail);
                g2.setColor(ORANGE);
                for (double t = 0.35; t < 1.0; t += 0.2) {
                    double x = pointOnCurve(tail, t, true);
                    double y = pointOnCurve(tail, t, false);
                    g2.fillPolygon(new int[]{(int) x - 6, (int) x + 2, (int) x + 6},
                            new int[]{(int) y - 6, (int) y - 18, (int) y - 4}, 3);
                }
                break;
            }
            case SNAKE: { // the tip of the tail comes out of the lowest coil
                double endY = down ? 196 : 172 + wag * 0.3;
                g2.setColor(fur);
                g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(150, 192 + bounce, 182, 198 + bounce, 184, endY + bounce));
                break;
            }
            case HORSE: { // long hanging hair tail
                double endX = down ? 168 : 176 + wag * 0.4;
                g2.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(132, 170 + bounce, 190, 150 + bounce, endX, 202 + bounce));
                break;
            }
            case GOAT: // short tail that points up
                g2.setColor(belly);
                g2.fillOval(136, 158 + (int) bounce, 16, 24);
                g2.setColor(furDark);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(136, 158 + (int) bounce, 16, 24);
                break;
            case MONKEY: { // long tail with a curl at the end
                double endX = down ? 186 : 180 + wag * 0.4;
                double endY = down ? 196 : 130 + wag * 0.5;
                g2.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(134, 182 + bounce, 196, 185 + bounce, endX, endY + bounce));
                g2.drawArc((int) endX - 16, (int) (endY + bounce) - 8, 16, 16, 0, 270);
                break;
            }
            case ROOSTER: { // a fan of colorful tail feathers
                double lift = down ? 40 : wag * 0.3;
                g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(0x2E7D32));
                g2.draw(new QuadCurve2D.Double(134, 168 + bounce, 175, 160 + bounce, 190, 128 + lift + bounce));
                g2.setColor(RED);
                g2.draw(new QuadCurve2D.Double(134, 165 + bounce, 165, 140 + bounce, 180, 104 + lift + bounce));
                g2.setColor(furDark);
                g2.draw(new QuadCurve2D.Double(132, 162 + bounce, 150, 130 + bounce, 162, 96 + lift + bounce));
                break;
            }
            case DOG: // short tail that wags a lot
                g2.draw(new QuadCurve2D.Double(135, 175 + bounce, 165, 165 + bounce,
                        down ? 170 : 165 + wag * 0.6, (down ? 195 : 135 - Math.abs(wag)) + bounce));
                break;
            case PIG: // curly tail
                g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawArc(138, 160 + (int) bounce, 18, 18, (int) (wag * 3), 300);
                g2.drawArc(148, 152 + (int) bounce, 12, 12, (int) (wag * 3) + 180, 270);
                break;
            default: // CAT: long curved tail
                g2.draw(longTail(bounce, wag, down));
                break;
        }
    }

    /** The long curved tail shared by the cat and the tiger. */
    private QuadCurve2D longTail(double bounce, double wag, boolean down) {
        double endX = down ? 185 : 170 + wag * 0.4;
        double endY = down ? 200 : 100 + wag;
        return new QuadCurve2D.Double(130, 180 + bounce, 190, 165 + bounce, endX, endY + bounce);
    }

    /** A point on a curve: t = 0 is the start, t = 1 is the end. */
    private double pointOnCurve(QuadCurve2D c, double t, boolean wantX) {
        double a = (1 - t) * (1 - t);
        double b = 2 * (1 - t) * t;
        double d = t * t;
        if (wantX) {
            return a * c.getX1() + b * c.getCtrlX() + d * c.getX2();
        }
        return a * c.getY1() + b * c.getCtrlY() + d * c.getY2();
    }

    private void drawBody(Graphics2D g2, double bounce) {
        int y = (int) bounce;
        // Back legs, body, belly, front paws
        g2.setColor(furDark);
        g2.fillOval(50, 178 + y, 38, 24);
        g2.fillOval(112, 178 + y, 38, 24);
        g2.setColor(fur);
        g2.fillOval(55, 100 + y, 90, 100);
        if (type == PetType.ROOSTER) { // wings at the sides
            g2.setColor(furDark);
            g2.fillOval(54, 125 + y, 24, 52);
            g2.fillOval(122, 125 + y, 24, 52);
        }
        g2.setColor(belly);
        g2.fillOval(74, 125 + y, 52, 68);
        g2.fillOval(72, 186 + y, 24, 16);
        g2.fillOval(104, 186 + y, 24, 16);
        // Toe lines on the front paws
        g2.setColor(LINE);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(80, 194 + y, 80, 200 + y);
        g2.drawLine(88, 194 + y, 88, 200 + y);
        g2.drawLine(112, 194 + y, 112, 200 + y);
        g2.drawLine(120, 194 + y, 120, 200 + y);
    }

    /** The snake has no legs: its body is three coils, one on top of the other. */
    private void drawCoils(Graphics2D g2, double bounce) {
        int y = (int) bounce;
        int[][] coils = {{38, 164, 124, 40}, {50, 136, 100, 38}, {62, 108, 76, 36}};
        g2.setStroke(new BasicStroke(2f));
        for (int[] c : coils) {
            g2.setColor(fur);
            g2.fillOval(c[0], c[1] + y, c[2], c[3]);
            g2.setColor(belly);
            g2.fillOval(c[0] + c[2] / 4, c[1] + c[3] / 2 + y, c[2] / 2, c[3] / 2 - 2);
            g2.setColor(furDark);
            g2.drawOval(c[0], c[1] + y, c[2], c[3]);
        }
    }

    private void drawHead(Graphics2D g2, double bounce, boolean sad) {
        int y = (int) (bounce * 1.2);
        drawEars(g2, y, sad);

        // Head
        g2.setColor(fur);
        g2.fillOval(45, 30 + y, 110, 92);

        switch (type) {
            case CAT: // three stripes on the forehead
                g2.setColor(furDark);
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(100, 36 + y, 100, 50 + y);
                g2.drawLine(88, 39 + y, 91, 51 + y);
                g2.drawLine(112, 39 + y, 109, 51 + y);
                break;
            case TIGER: // black stripes on the forehead and cheeks
                g2.setColor(BLACK);
                g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(100, 34 + y, 100, 48 + y);
                g2.drawLine(88, 37 + y, 92, 49 + y);
                g2.drawLine(112, 37 + y, 108, 49 + y);
                g2.drawLine(47, 70 + y, 60, 74 + y);
                g2.drawLine(48, 82 + y, 60, 82 + y);
                g2.drawLine(153, 70 + y, 140, 74 + y);
                g2.drawLine(152, 82 + y, 140, 82 + y);
                break;
            case DOG: // a brown patch around one eye
                g2.setColor(new Color(0xBCAAA4));
                g2.fillOval(106, 58 + y, 36, 32);
                break;
            case OX:
            case HORSE: // a big light muzzle
                g2.setColor(belly);
                g2.fillOval(68, 80 + y, 64, 40);
                if (type == PetType.HORSE) { // a tuft of mane on the forehead
                    g2.setColor(furDark);
                    g2.fillOval(82, 24 + y, 18, 20);
                    g2.fillOval(96, 20 + y, 18, 22);
                    g2.fillOval(90, 32 + y, 16, 16);
                }
                break;
            case DRAGON: // orange spikes on top of the head
                g2.setColor(ORANGE);
                g2.fillPolygon(new int[]{86, 92, 98}, new int[]{34 + y, 18 + y, 32 + y}, 3);
                g2.fillPolygon(new int[]{94, 100, 106}, new int[]{31 + y, 12 + y, 31 + y}, 3);
                g2.fillPolygon(new int[]{102, 108, 114}, new int[]{32 + y, 18 + y, 34 + y}, 3);
                break;
            case SNAKE: // spots on the head
                g2.setColor(furDark);
                g2.fillOval(84, 40 + y, 10, 8);
                g2.fillOval(106, 40 + y, 10, 8);
                g2.fillOval(95, 50 + y, 10, 8);
                break;
            case MONKEY: // light face around the eyes and the mouth
                g2.setColor(belly);
                g2.fillOval(60, 56 + y, 42, 40);
                g2.fillOval(98, 56 + y, 42, 40);
                g2.fillOval(70, 78 + y, 60, 40);
                break;
            case ROOSTER: // red comb on top of the head
                g2.setColor(RED);
                g2.fillOval(82, 18 + y, 16, 22);
                g2.fillOval(93, 10 + y, 16, 28);
                g2.fillOval(105, 18 + y, 16, 22);
                break;
            default:
                break;
        }
    }

    /** Ears (and horns) are what makes each animal different. Sad ears hang down. */
    private void drawEars(Graphics2D g2, int y, boolean sad) {
        switch (type) {
            case RAT: // very big pink ears
                drawRoundEars(g2, y, sad, 50, fur, PINK);
                break;
            case TIGER:
                drawRoundEars(g2, y, sad, 30, fur, Color.WHITE);
                break;
            case OX: { // curved horns and small ears at the sides
                g2.setColor(HORN);
                g2.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(70, 46 + y, 30, 44 + y, 36, 12 + y));
                g2.draw(new QuadCurve2D.Double(130, 46 + y, 170, 44 + y, 164, 12 + y));
                drawSideEars(g2, y, sad, fur);
                break;
            }
            case GOAT: { // small horns that curl back, floppy ears
                g2.setColor(new Color(0x8D6E63));
                g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.draw(new QuadCurve2D.Double(82, 40 + y, 72, 8 + y, 56, 22 + y));
                g2.draw(new QuadCurve2D.Double(118, 40 + y, 128, 8 + y, 144, 22 + y));
                drawSideEars(g2, y, sad, furDark);
                break;
            }
            case DRAGON: { // yellow horns and fins at the sides
                g2.setColor(new Color(0xFFCA28));
                g2.fillPolygon(new int[]{68, 64, 84}, new int[]{46 + y, 8 + y, 38 + y}, 3);
                g2.fillPolygon(new int[]{132, 136, 116}, new int[]{46 + y, 8 + y, 38 + y}, 3);
                int fin = sad ? 14 : 0;
                g2.setColor(furDark);
                g2.fillPolygon(new int[]{50, 24, 52}, new int[]{62 + y, 50 + y + fin, 82 + y}, 3);
                g2.fillPolygon(new int[]{150, 176, 148}, new int[]{62 + y, 50 + y + fin, 82 + y}, 3);
                break;
            }
            case HORSE: { // tall narrow ears
                int tipX = sad ? 38 : 68;
                int tipY = sad ? 30 : 4;
                g2.setColor(fur);
                g2.fillPolygon(new int[]{62, tipX, 88}, new int[]{54 + y, tipY + y, 38 + y}, 3);
                g2.fillPolygon(new int[]{138, 200 - tipX, 112}, new int[]{54 + y, tipY + y, 38 + y}, 3);
                break;
            }
            case MONKEY: { // round ears at the sides of the head
                int drop = sad ? 8 : 0;
                g2.setColor(fur);
                g2.fillOval(28, 58 + y + drop, 34, 34);
                g2.fillOval(138, 58 + y + drop, 34, 34);
                g2.setColor(belly);
                g2.fillOval(36, 66 + y + drop, 18, 18);
                g2.fillOval(146, 66 + y + drop, 18, 18);
                break;
            }
            case SNAKE:
            case ROOSTER: // no ears
                break;
            case DOG: { // floppy ears at the sides of the head
                int drop = sad ? 12 : 0;
                g2.setColor(furDark);
                g2.fillOval(34, 44 + y + drop, 28, 58);
                g2.fillOval(138, 44 + y + drop, 28, 58);
                break;
            }
            case PIG: { // small triangle ears, pointing out to the sides when sad
                int tipX = sad ? 40 : 60;
                int tipY = sad ? 44 : 24;
                g2.setColor(furDark);
                g2.fillPolygon(new int[]{58, tipX, 88}, new int[]{60 + y, tipY + y, 42 + y}, 3);
                g2.fillPolygon(new int[]{142, 200 - tipX, 112}, new int[]{60 + y, tipY + y, 42 + y}, 3);
                break;
            }
            default: { // CAT: pointed ears that droop to the sides when sad
                int tipX = sad ? 34 : 72;    // x of the left ear tip (the right one is mirrored)
                int tipY = sad ? 40 : 10;
                int innerX = sad ? 46 : 74;
                int innerY = sad ? 44 : 24;
                g2.setColor(fur);
                g2.fillPolygon(new int[]{52, tipX, 92}, new int[]{62 + y, tipY + y, 42 + y}, 3);
                g2.fillPolygon(new int[]{148, 200 - tipX, 108}, new int[]{62 + y, tipY + y, 42 + y}, 3);
                g2.setColor(PINK);
                g2.fillPolygon(new int[]{62, innerX, 84}, new int[]{56 + y, innerY + y, 46 + y}, 3);
                g2.fillPolygon(new int[]{138, 200 - innerX, 116}, new int[]{56 + y, innerY + y, 46 + y}, 3);
                break;
            }
        }
    }

    /**
     * Two round ears on top of the head. "size" is the diameter of an ear.
     * When the pet is sad the ears slide down to the sides of the head.
     */
    private void drawRoundEars(Graphics2D g2, int y, boolean sad, int size, Color outer, Color inner) {
        int centerY = (sad ? 52 : 38) + y;
        int leftX = sad ? 52 : 62;       // center of the left ear (the right one is mirrored)
        int rightX = 200 - leftX;
        int innerSize = size / 2;
        g2.setColor(outer);
        g2.fillOval(leftX - size / 2, centerY - size / 2, size, size);
        g2.fillOval(rightX - size / 2, centerY - size / 2, size, size);
        g2.setColor(inner);
        g2.fillOval(leftX - innerSize / 2, centerY - innerSize / 2, innerSize, innerSize);
        g2.fillOval(rightX - innerSize / 2, centerY - innerSize / 2, innerSize, innerSize);
    }

    /** Long ears that stick out to the sides (ox, goat). They hang lower when sad. */
    private void drawSideEars(Graphics2D g2, int y, boolean sad, Color color) {
        double angle = Math.toRadians(sad ? 35 : 10);
        g2.setColor(color);
        Graphics2D ear = (Graphics2D) g2.create();
        ear.rotate(-angle, 54, 62 + y);
        ear.fillOval(22, 54 + y, 36, 16);
        ear.dispose();
        ear = (Graphics2D) g2.create();
        ear.rotate(angle, 146, 62 + y);
        ear.fillOval(142, 54 + y, 36, 16);
        ear.dispose();
    }

    private void drawFace(Graphics2D g2, double bounce) {
        int y = (int) (bounce * 1.2);
        int eyeY = 75 + y;
        // Blink: eyes closed for a short moment about every 4 seconds
        boolean blink = (phase % 8.0) > 7.7;

        g2.setColor(LINE);
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (mood) {
            case HAPPY: // happy closed-arc eyes
                g2.drawArc(66, eyeY - 6, 20, 16, 20, 140);
                g2.drawArc(114, eyeY - 6, 20, 16, 20, 140);
                break;
            case SLEEPY: // closed eyes
                g2.drawArc(66, eyeY - 10, 20, 14, 200, 140);
                g2.drawArc(114, eyeY - 10, 20, 14, 200, 140);
                break;
            default: // OK and SAD: round eyes with a white shine, they blink
                if (blink) {
                    g2.drawLine(68, eyeY, 84, eyeY);
                    g2.drawLine(116, eyeY, 132, eyeY);
                } else {
                    g2.fillOval(68, eyeY - 9, 15, 17);
                    g2.fillOval(117, eyeY - 9, 15, 17);
                    g2.setColor(Color.WHITE);
                    g2.fillOval(73, eyeY - 6, 5, 5);
                    g2.fillOval(122, eyeY - 6, 5, 5);
                }
                break;
        }

        // Cheeks
        g2.setColor(new Color(255, 138, 128, 140));
        g2.fillOval(56, 88 + y, 18, 10);
        g2.fillOval(126, 88 + y, 18, 10);

        drawNose(g2, y);
        drawMouth(g2, y);

        // Whiskers for cat, tiger and rat
        if (type == PetType.CAT || type == PetType.TIGER || type == PetType.RAT) {
            g2.setColor(LINE);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(40, 88 + y, 66, 92 + y);
            g2.drawLine(42, 98 + y, 66, 96 + y);
            g2.drawLine(160, 88 + y, 134, 92 + y);
            g2.drawLine(158, 98 + y, 134, 96 + y);
        }

        if (type == PetType.GOAT) { // a small beard under the chin
            g2.setColor(new Color(0xE0E0E0));
            g2.fillPolygon(new int[]{92, 108, 100}, new int[]{116 + y, 116 + y, 138 + y}, 3);
        }

        if (mood == PetMood.SAD) { // a tear
            g2.setColor(new Color(0x64B5F6));
            g2.fillOval(70, eyeY + 10, 7, 11);
        }
    }

    private void drawMouth(Graphics2D g2, int y) {
        if (type == PetType.ROOSTER) {
            return; // the beak is the mouth
        }
        int mouthY;
        switch (type) {
            case PIG:
                mouthY = 102 + y;
                break;
            case OX:
            case HORSE:
                mouthY = 104 + y;
                break;
            case MONKEY:
                mouthY = 96 + y;
                break;
            default:
                mouthY = 92 + y;
                break;
        }
        g2.setColor(LINE);
        g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (mood == PetMood.SAD) {
            g2.drawArc(90, mouthY + 8, 20, 12, 20, 140);    // frown
        } else if (mood == PetMood.SLEEPY) {
            g2.drawOval(96, mouthY + 6, 8, 7);              // small "o" mouth
        } else {
            g2.drawArc(88, mouthY, 12, 10, 200, 140);       // "w" mouth
            g2.drawArc(100, mouthY, 12, 10, 200, 140);
            if (type == PetType.DOG && mood == PetMood.HAPPY) {
                g2.setColor(PINK);                          // tongue out
                g2.fillRoundRect(95, mouthY + 7, 10, 12, 8, 8);
            } else if (type == PetType.SNAKE) {
                g2.setColor(RED);                           // forked tongue
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(100, mouthY + 8, 100, mouthY + 18);
                g2.drawLine(100, mouthY + 18, 95, mouthY + 23);
                g2.drawLine(100, mouthY + 18, 105, mouthY + 23);
            }
        }
    }

    private void drawNose(Graphics2D g2, int y) {
        switch (type) {
            case DOG: // big black nose
                g2.setColor(LINE);
                g2.fillOval(91, 84 + y, 18, 12);
                break;
            case PIG: // snout with two nostrils
                g2.setColor(furDark);
                g2.fillOval(84, 84 + y, 32, 20);
                g2.setColor(new Color(0xAD1457));
                g2.fillOval(92, 90 + y, 6, 8);
                g2.fillOval(102, 90 + y, 6, 8);
                break;
            case OX:
            case HORSE: // two nostrils on the muzzle
                g2.setColor(LINE);
                g2.fillOval(84, 92 + y, 8, 6);
                g2.fillOval(108, 92 + y, 8, 6);
                break;
            case DRAGON:
            case SNAKE:
            case MONKEY: // two small nostrils
                g2.setColor(LINE);
                g2.fillOval(94, 86 + y, 4, 4);
                g2.fillOval(102, 86 + y, 4, 4);
                break;
            case ROOSTER: // orange beak and a red wattle under it
                g2.setColor(RED);
                g2.fillOval(95, 96 + y, 10, 16);
                g2.setColor(ORANGE);
                g2.fillPolygon(new int[]{90, 110, 100}, new int[]{84 + y, 84 + y, 100 + y}, 3);
                break;
            case RAT: // round pink nose
                g2.setColor(PINK);
                g2.fillOval(95, 87 + y, 10, 9);
                break;
            default: // CAT, TIGER and GOAT: small pink triangle
                g2.setColor(PINK);
                g2.fillPolygon(new int[]{94, 106, 100}, new int[]{88 + y, 88 + y, 95 + y}, 3);
                break;
        }
    }

    /** Floating hearts when happy, "z Z" when sleeping. */
    private void drawExtras(Graphics2D g2) {
        if (mood == PetMood.HAPPY) {
            drawHeart(g2, 160, 40 - (phase * 12 % 30), 1.0);
            drawHeart(g2, 28, 55 - ((phase * 12 + 15) % 30), 0.7);
        } else if (mood == PetMood.SLEEPY) {
            g2.setColor(Theme.PRIMARY);
            g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 16));
            double rise = phase * 8 % 20;
            g2.drawString("z", 150, (float) (45 - rise));
            g2.setFont(new Font(Theme.FONT_NAME, Font.BOLD, 22));
            g2.drawString("Z", 165, (float) (30 - rise));
        }
    }

    private void drawHeart(Graphics2D g2, double x, double y, double size) {
        Path2D heart = new Path2D.Double();
        double s = 14 * size;
        heart.moveTo(x, y + s * 0.3);
        heart.curveTo(x, y, x - s * 0.5, y, x - s * 0.5, y + s * 0.3);
        heart.curveTo(x - s * 0.5, y + s * 0.6, x, y + s * 0.8, x, y + s);
        heart.curveTo(x, y + s * 0.8, x + s * 0.5, y + s * 0.6, x + s * 0.5, y + s * 0.3);
        heart.curveTo(x + s * 0.5, y, x, y, x, y + s * 0.3);
        g2.setColor(new Color(0xEF5350));
        g2.fill(heart);
    }
}
