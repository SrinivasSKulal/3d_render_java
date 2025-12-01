package org.example;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;

class Vertex {

    double x;
    double y;
    double z;

    Vertex(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
}

class Triangle {

    Vertex v1;
    Vertex v2;
    Vertex v3;
    Color color;

    Triangle(Vertex v1, Vertex v2, Vertex v3, Color color) {
        this.v1 = v1;
        this.v2 = v2;
        this.v3 = v3;
        this.color = color;
    }

}

class Matrix3 {

    double[] values;

    Matrix3(double[] values) {
        this.values = values;
    }

    Matrix3 multiply(Matrix3 other) {
        double[] result = new double[9];
        for (int row = 0; row < 3; row++) {
            for (int cols = 0; cols < 3; cols++) {
                for (int i = 0; i < 3; i++) {
                    result[row * 3 + cols] += this.values[row * 3 + i] * other.values[i * 3 + cols];
                }
            }
        }
        return new Matrix3(result);
    }

    Vertex transform(Vertex in) {
        return new Vertex(
                in.x * values[0] + in.y * values[3] + in.z * values[6],
                in.x * values[1] + in.y * values[4] + in.z * values[7],
                in.x * values[2] + in.y * values[5] + in.z * values[8]
        );
    }

}

public class Main {

    public static void main(String[] args) {
        List<Triangle> tris = new ArrayList<>();
        tris.add(new Triangle(new Vertex(100, 100, 100),
                new Vertex(-100, -100, 100),
                new Vertex(-100, 100, -100),
                Color.WHITE));
        tris.add(new Triangle(new Vertex(100, 100, 100),
                new Vertex(-100, -100, 100),
                new Vertex(100, -100, -100),
                Color.RED));
        tris.add(new Triangle(new Vertex(-100, 100, -100),
                new Vertex(100, -100, -100),
                new Vertex(100, 100, 100),
                Color.GREEN));
        tris.add(new Triangle(new Vertex(-100, 100, -100),
                new Vertex(100, -100, -100),
                new Vertex(-100, -100, 100),
                Color.BLUE));

        JFrame frame = new JFrame();
        Container pane = frame.getContentPane();
        pane.setLayout(new BorderLayout());

        JSlider headingslider = new JSlider(0, 360, 180);
        pane.add(headingslider, BorderLayout.SOUTH);

        JSlider pitchslider = new JSlider(SwingConstants.VERTICAL, -90, 90, 0);
        pane.add(pitchslider, BorderLayout.EAST);

        JPanel renderPanel = new JPanel() {
            public void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(Color.BLACK);
                g2.fillRect(0, 0, getWidth(), getHeight());

                double heading = Math.toRadians(headingslider.getValue());
                Matrix3 headingtransform = new Matrix3(new double[]{
                    Math.cos(heading), 0, -Math.sin(heading),
                    0, 1, 0,
                    Math.sin(heading), 0, Math.cos(heading)
                });
                double pitch = Math.toRadians(pitchslider.getValue());
                Matrix3 pitchtransform = new Matrix3(new double[]{
                    1, 0, 0,
                    0, Math.cos(pitch), Math.sin(pitch),
                    0, -Math.sin(pitch), Math.cos(pitch)
                });

                Matrix3 transform = headingtransform.multiply(pitchtransform);

                // g2.translate(getWidth()/2 , getHeight()/2);
                g2.setColor(Color.WHITE);

                BufferedImage img = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
                double[] zBuffer = new double[img.getWidth()* img.getHeight()];
                for(int q = 0 ; q <zBuffer.length ; q++){
                    zBuffer[q] = Double.NEGATIVE_INFINITY;
                }
                for (Triangle t : tris) {


                    Vertex v1 = transform.transform(t.v1);
                    Vertex v2 = transform.transform(t.v2);
                    Vertex v3 = transform.transform(t.v3);

                    v1.x += getWidth() / 2;
                    v1.y += getHeight() / 2;
                    v2.x += getWidth() / 2;
                    v2.y += getHeight() / 2;
                    v3.x += getWidth() / 2;
                    v3.y += getHeight() / 2;

                    Vertex ab = new Vertex(v2.x - v1.x  , v2.y - v1.y , v2.z - v1.z);
                    Vertex ac = new Vertex(v3.x - v1.x , v3.y - v1.y , v3.z - v1.z);
                    Vertex norm =  new Vertex(
                            ab.y * ac.z - ab.z* ac.y,
                            ab.z* ac.x - ab.x * ac.z,
                            ab.x * ac.y - ab.y * ac.x
                    );
                    double normallength = Math.sqrt(norm.x * norm.x + norm.y * norm.y + norm.z*norm.z);
                    norm.x /= normallength;
                    norm.y /= normallength;
                    norm.z /= normallength;
                    double anglscos = Math.abs(norm.z);
                    int minX = (int) Math.max(0, Math.ceil(Math.min(v1.x, Math.min(v2.x, v3.x))));
                    int maxX = (int) Math.min(img.getWidth() - 1, Math.floor(Math.max(v1.x, Math.max(v2.x, v3.x))));

                    int minY = (int) Math.max(0, Math.ceil(Math.min(v1.y, Math.min(v2.y, v3.y))));
                    int maxY = (int) Math.min(img.getHeight() - 1, Math.floor(Math.max(v1.y, Math.max(v2.y, v3.y))));

                    double trianglearea = (v1.y - v3.y) * (v2.x - v3.x) + (v2.y - v3.y) * (v3.x - v1.x);
                    for (int y = minY; y <= maxY; y++) {
                        for (int x = minX; x <= maxX; x++) {
                            double b1
                                    = ((y - v3.y) * (v2.x - v3.x) + (v2.y - v3.y) * (v3.x - x)) / trianglearea;
                            double b2
                                    = ((y - v1.y) * (v3.x - v1.x) + (v3.y - v1.y) * (v1.x - x)) / trianglearea;
                            double b3
                                    = ((y - v2.y) * (v1.x - v2.x) + (v1.y - v2.y) * (v2.x - x)) / trianglearea;
                            if (b1 >= 0 && b1 <= 1 && b2 >= 0 && b2 <= 1 && b3 >= 0 && b3 <= 1) {
                                double depth = b1*v1.z + b2*v2.z + b3*v3.z;
                                int zIndex =y*img.getWidth()+ x;
                                if (zBuffer[zIndex] < depth){
                                    img.setRGB(x, y, t.color.getRGB());
                                }
                            }
                        }
                    }

                    Path2D path = new Path2D.Double();
                    path.moveTo(v1.x, v1.y);
                    path.lineTo(v2.x, v2.y);
                    path.lineTo(v3.x, v3.y);
                    path.closePath();
                    g2.draw(path);
                }

                g2.drawImage(img, 0, 0, null);

            }
        };
        headingslider.addChangeListener(e -> renderPanel.repaint());
        pitchslider.addChangeListener(e -> renderPanel.repaint());
        pane.add(renderPanel, BorderLayout.CENTER);
        frame.setSize(400, 400);
        frame.setVisible(true);
    }


    public static Color getShade(Color color , double shade){
        double redlinear = Math.pow(color.getRed(), 2.4) *shade;
        double greenlinear = Math.pow(color.getGreen() , 2.4) * shade;
        double bluelinear = Math.pow(color.getBlue() , 2.4) * shade;


        int red = (int) Math.pow(redlinear, 1/2.4);
        int green = (int) Math.pow(greenlinear , 1/2.4);
        int blue  = (int) Math.pow(bluelinear , 1/2.4);
        return new Color(red , green , blue);
    }
    public static List inflate(List<Triangle> tris){
        List<Triangle> result = new ArrayList<>();

        for (Triangle t : tris){
            Vertex m1 = new Vertex((t.v1.x+t.v2.x)/2 , (t.v1.y+t.v2.y)/2 , (t.v1.z + t.v2.z)/2);
            Vertex m2 = new Vertex((t.v2.x+t.v3.x)/2 , (t.v2.y+t.v3.y)/2 , (t.v2.z + t.v3.z)/2);
            Vertex m3 = new Vertex((t.v1.x+t.v3.x)/2 , (t.v1.y+t.v3.y)/2 , (t.v1.z + t.v3.z)/2);

            result.add(new Triangle(t.v1 , m1 , m3 , t.color));
            result.add(new Triangle(t.v2 , m1 , m2, t.color));
            result.add(new Triangle(t.v3 , m2,m3 , t.color ));
            result.add(new Triangle(m1 , m2 , m3 , t.color));
        }
        for (Triangle t : result){
            for (Vertex v : new Vertex[] {t.v1 , t.v2 , t.v3}){
                double l = Math.sqrt(v.x * v.x + v.y*v.y + v.z*v.z)/Math.sqrt(30000);
                v.x /= 1;
                v.y /= 1;
                v.z /= 1;
            }
        }
        return result;
    }
}
