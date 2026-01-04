import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.swing.*;

public class ShapeSOMApp extends JFrame {
	private JToggleButton fitInteriorButton;
    private boolean fitInterior = false;
    private DrawingPanel drawingPanel,drawingPanel2;
    private SOMPanel somPanel;
    private JButton startButton, clearButton;
    private Timer timer;
    private SOM som,outlineSOM;
    Boolean drawing1=true,drawing2=false,drawing3=false;

    public ShapeSOMApp() {
        super("SOM Shape Fitting");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        drawingPanel = new DrawingPanel();
        drawingPanel2 = new DrawingPanel();
        somPanel = new SOMPanel();

        JPanel control = new JPanel();
        startButton = new JButton("Start");
        clearButton = new JButton("Clear");
        fitInteriorButton = new JToggleButton("Dopasuj: Krawedz");
        fitInteriorButton.addActionListener(e -> {
            fitInterior = fitInteriorButton.isSelected();
            somPanel.setMode(fitInterior);
            fitInteriorButton.setText(fitInterior ? "Dopasuj: Kształt" : "Dopasuj: Krawedz");
        });
        control.add(fitInteriorButton);
        control.add(startButton);
        control.add(clearButton);
        
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(new JLabel("Ksztalt 1", SwingConstants.CENTER), BorderLayout.NORTH);
        leftPanel.add(drawingPanel, BorderLayout.CENTER);
        
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(new JLabel("Ksztalt 2", SwingConstants.CENTER), BorderLayout.NORTH);
        rightPanel.add(drawingPanel2, BorderLayout.CENTER);
        
        add(leftPanel, BorderLayout.WEST);
        add(somPanel, BorderLayout.CENTER);
        add(rightPanel,BorderLayout.EAST);
        add(control, BorderLayout.SOUTH);

        timer = new Timer(30, e -> {
            List<Vec2D> shape = drawingPanel.getShapePoints();
            List<Vec2D> shape2 = drawingPanel2.getShapePoints();
            boolean s1_cl=isShapeClosed(shape);
            boolean s2_cl=isShapeClosed(shape2);
            if (shape.isEmpty()) return;
            if (shape2.isEmpty()) return;
            for(int i=0;i<20;i++) {
            if (!shape.isEmpty()&&drawing1) {
            	Vec2D input;
            	if(fitInterior) {
            		input = sampleInteriorPoint(shape, drawingPanel.getWidth(), drawingPanel.getHeight());
            		drawing1=som.ucz(input);
                    somPanel.setNeurons(som.getNeurons());
            	}else {
            		input = shape.get(new Random().nextInt(shape.size()));
            		drawing1=outlineSOM.ucz(input);
            		somPanel.setClose(s1_cl);
                    somPanel.setChain(outlineSOM.getChain());
            	}
                if(!drawing1) {
                	drawing2=true;
                	if(fitInterior) 
                		som.reset();
                	else
                		outlineSOM.reset();
                }
            }
            if(!shape2.isEmpty()&&drawing2) {
            	Vec2D input;
            	if(fitInterior) {
            		input = sampleInteriorPoint(shape2, drawingPanel.getWidth(), drawingPanel.getHeight());
            		drawing2=som.ucz(input);
                    somPanel.setNeurons(som.getNeurons());
            	}else {
            		input = shape2.get(new Random().nextInt(shape2.size()));
            		drawing2=outlineSOM.ucz(input);
            		somPanel.setClose(s2_cl);
                    somPanel.setChain(outlineSOM.getChain());
            	}
                 if(!drawing2) {
                 	drawing1=true;
                 	if(fitInterior) 
                    	som.reset();
                    else
                    	outlineSOM.reset();
                 }
            }
            if(!shape.isEmpty()&&drawing3) {
            	Vec2D input;
            	if(fitInterior) {
            		input = sampleInteriorPoint(shape, drawingPanel.getWidth(), drawingPanel.getHeight());
            		drawing3=som.ucz(input);
                    somPanel.setNeurons(som.getNeurons());
            	}else {
            		input = shape.get(new Random().nextInt(shape.size()));
            		drawing3=outlineSOM.ucz(input);
                    somPanel.setChain(outlineSOM.getChain());
            	}
               
           }
            if(!drawing1&&!drawing2&&!drawing3) {
            	fitInteriorButton.setVisible(true);
            	startButton.setVisible(true);
            }
            
        }
        });

        startButton.addActionListener(e -> {
            if (!drawingPanel.getShapePoints().isEmpty()) {
            	List<Vec2D> shape1 = drawingPanel.getShapePoints();
                List<Vec2D> shape2 = drawingPanel2.getShapePoints();

                if (shape1.isEmpty() || shape2.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Both shapes must be drawn.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if(fitInterior) {
                if (!isShapeClosed(shape1)) {
                    JOptionPane.showMessageDialog(this, "Left shape is not closed. Please complete the shape.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (!isShapeClosed(shape2)) {
                    JOptionPane.showMessageDialog(this, "Right shape is not closed. Please complete the shape.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                }
                initSOM();
            	fitInteriorButton.setVisible(false);
            	startButton.setVisible(false);
            	somPanel.hideInstructions();
                timer.start();
            }
        });
        clearButton.addActionListener(e -> {
            timer.stop();
            drawingPanel.clear();
            drawingPanel2.clear();
            som = null;
            somPanel.setNeurons(null);
            somPanel.setChain(null);
            somPanel.showInstructions();
            drawing1=true;
            drawing2=false;
            drawing3=false;
            fitInteriorButton.setVisible(true);
        	startButton.setVisible(true);
            somPanel.repaint();
        });

        setSize(1000, 600);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    private Vec2D sampleInteriorPoint(List<Vec2D> shapePts, int panelW, int panelH) {
        Polygon poly = new Polygon();
        for (Vec2D v : shapePts) {
            int x = (int) ((v.x + 1) * 0.5 * panelW);
            int y = (int) ((v.y + 1) * 0.5 * panelH);
            poly.addPoint(x, y);
        }

        Rectangle bounds = poly.getBounds();
        Random rnd = new Random();
        int tx, ty;
        do {
            tx = bounds.x + rnd.nextInt(bounds.width + 1);
            ty = bounds.y + rnd.nextInt(bounds.height + 1);
        } while (!poly.contains(tx, ty));

        double nx = 2.0 * tx / panelW - 1.0;
        double ny = 2.0 * ty / panelH - 1.0;
        return new Vec2D(nx, ny);
    }

    private void initSOM() {
        som = new SOM(20, 20, 0.1, 0.999, 0.999);
        outlineSOM = new SOM(40, 1, 0.1, 0.9992, 0.9997);
        somPanel.setNeurons(som.getNeurons());
        somPanel.setChain(outlineSOM.getChain());
    }
    
    boolean isShapeClosed(List<Vec2D> shape) {
        if (shape.size() < 3) return false;
        Vec2D first;
        Vec2D last;
        double min_dist=Double.MAX_VALUE;
        for(int i=0;i<shape.size()-1;i++) {
        	if(shape.get(i)==shape.get(i+1)) {
        		i++;
        	}
        	
        	for(int j=shape.size()-1;j>i;j--) {
        		if(shape.get(j)==shape.get(j-1)) {
            		j--;
            	}
        		if(j-i==1) {
        			continue;
        		}
        	first=shape.get(i);
        	last=shape.get(j);
        	double dist2 = (first.x - last.x)*(first.x - last.x) + (first.y - last.y)*(first.y - last.y);
        	if(dist2<min_dist) {
        		min_dist=dist2;
        		if(min_dist< 0.00005) {
        			return true;
        		}
        	}
        	}
        	}
        return false;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ShapeSOMApp::new);
    }
}

class DrawingPanel extends JPanel {
    private List<Vec2D> shapePoints = new ArrayList<>();
    private int width, height;

    public DrawingPanel() {
        setPreferredSize(new Dimension(300, 600));
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                addPoint(e.getX(), e.getY());
            }
            @Override
            public void mousePressed(MouseEvent e) {
                addPoint(e.getX(), e.getY());
            }
            @Override
            public void mouseReleased(MouseEvent e) {
            	addPoint(e.getX(), e.getY());
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private void addPoint(int x, int y) {
        width = getWidth(); height = getHeight();
        double nx = 2.0 * x / width - 1.0;
        double ny = 2.0 * y / height - 1.0;
        shapePoints.add(new Vec2D(nx, ny));
        repaint();
    }

    public List<Vec2D> getShapePoints() {
        return shapePoints;
    }

    public void clear() {
        shapePoints.clear();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        for (int i = 1; i < shapePoints.size(); i++) {
            Vec2D a = shapePoints.get(i - 1);
            Vec2D b = shapePoints.get(i);
            if(a.x==b.x&&a.y==b.y) {
				i+=2;
				continue;
			}
            int x1 = (int) ((a.x + 1) / 2 * getWidth());
            int y1 = (int) ((a.y + 1) / 2 * getHeight());
            int x2 = (int) ((b.x + 1) / 2 * getWidth());
            int y2 = (int) ((b.y + 1) / 2 * getHeight());
            g.drawLine(x1, y1, x2, y2);
        }
    }
    
}

class SOMPanel extends JPanel {
    private Vec2D[][] neurons;
    private Vec2D[] chain;
    boolean mode=false;
    boolean isClosed=false;
    private boolean showInstructions = true;
    
    public SOMPanel() {
        setPreferredSize(new Dimension(400, 600));
        setBackground(Color.WHITE);
    }

    public void setNeurons(Vec2D[][] neurons) {
        this.neurons = neurons;
        repaint();
    }
    public void setChain(Vec2D[] chain) {
        this.chain = chain;
        repaint();
    }
    public void setMode(boolean mode) {
        this.mode = mode;
        repaint();
    }
    public void setClose(boolean close) {
        this.isClosed = close;
        repaint();
    }
    public void hideInstructions() {
        showInstructions = false;
        repaint();
    }

    public void showInstructions() {
        showInstructions = true;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth(), h = getHeight();
        if (showInstructions) {
            g.setColor(Color.GRAY);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            g.drawString("<-Narysuj ksztalt po lewej", 20, h / 4 - 10);
            g.drawString("Narysuj ksztalt po prawej->", w - 220, h *3/4 - 10);
            return;
        }
        if(mode){
        if (neurons == null) return;
        
        g.setColor(Color.BLUE);
        for (int i = 0; i < neurons.length; i++) {
            for (int j = 0; j < neurons[i].length; j++) {
                int x = (int) ((neurons[i][j].x + 1) / 2 * w);
                int y = (int) ((neurons[i][j].y + 1) / 2 * h);
                if (i + 1 < neurons.length) {
                    int x2 = (int) ((neurons[i + 1][j].x + 1) / 2 * w);
                    int y2 = (int) ((neurons[i + 1][j].y + 1) / 2 * h);
                    g.drawLine(x, y, x2, y2);
                }
                if (j + 1 < neurons[i].length) {
                    int x2 = (int) ((neurons[i][j + 1].x + 1) / 2 * w);
                    int y2 = (int) ((neurons[i][j + 1].y + 1) / 2 * h);
                    g.drawLine(x, y, x2, y2);
                }
            }
        }
        g.setColor(Color.RED);
        for (Vec2D[] row : neurons) {
            for (Vec2D v : row) {
                int x = (int) ((v.x + 1) / 2 * w);
                int y = (int) ((v.y + 1) / 2 * h);
                g.fillOval(x - 3, y - 3, 6, 6);
            }
        }
        }else {
        	if (chain == null || chain.length < 2) return;
            for (int i = 0; i < chain.length-1; i++) {
                Vec2D a = chain[i];
                Vec2D b = chain[i + 1];
                int x1 = (int) ((a.x + 1) / 2 * w), y1 = (int) ((a.y + 1) / 2 * h);
                int x2 = (int) ((b.x + 1) / 2 * w), y2 = (int) ((b.y + 1) / 2 * h);
                if(Math.abs(x1-x2+y1-y2)<50) {
                g.setColor(Color.BLUE);
                g.drawLine(x1, y1, x2, y2);
                }
                g.setColor(Color.RED);
                g.fillOval(x1 - 3, y1 - 3, 6, 6);
            }
            
            Vec2D last = chain[chain.length - 1];
            int lx = (int) ((last.x + 1) / 2 * w), ly = (int) ((last.y + 1) / 2 * h);
            int fx=(int)((chain[0].x +1)/2*w),fy=(int)((chain[0].y +1)/2*h );
            if(isClosed) {
            if(Math.abs(fx-lx+fy-ly)<50) {
            g.setColor(Color.BLUE);
            g.drawLine(lx, ly,fx,fy);
            }
            }
            g.setColor(Color.RED);
            g.fillOval(lx - 3, ly - 3, 6, 6);
        }
    }
}

class SOM {
    private Vec2D[][] neurony;
    private Vec2D[] chain;
    private double eta, epsEta;
    private double S, epsS;
    private double deff_s,def_eta;

    public SOM(int w, int h, double aeta, double aepsEta, double aepsS) {
        eta=def_eta = aeta; epsEta = aepsEta;
        S =deff_s= Math.sqrt(w * h);
        epsS = aepsS;
        Random r = new Random();
        if(h>1) {
        neurony = new Vec2D[h][w];
        for (int i = 0; i < h; i++) {
            for (int j = 0; j < w; j++) {
                double a = (r.nextDouble() * 2 - 1) * 0.01;
                double b = (r.nextDouble() * 2 - 1) * 0.01;
                neurony[i][j] = new Vec2D(a, b);
            }
        }
        }
        else {
        	chain = new Vec2D[w];
        	double radius = 0.1; 
        	for (int i = 0; i < w; i++) {
        	    double angle = 2 * Math.PI * i / w;
        	    double x = (r.nextDouble() * 2 - 1) * 0.01;
        	    double y = (r.nextDouble() * 2 - 1) * 0.01;
        	    chain[i] = new Vec2D(x, y);
        	}
        }
    }

    public Vec2D[][] getNeurons() { return neurony; }
    public Vec2D[] getChain() { return chain; }

    public boolean ucz(Vec2D wejscia) {
        int bestI = 0, bestJ = 0;
        if(chain==null) {
	        double minDist = dist2(neurony[0][0], wejscia);
	        for (int i = 0; i < neurony.length; i++) {
	            for (int j = 0; j < neurony[i].length; j++) {
	                double d = dist2(neurony[i][j], wejscia);
	                if (d < minDist) {
	                    minDist = d; bestI = i; bestJ = j;
	                }
	            }
	        }
	        int radius = (int) S;
	        for (int i = Math.max(0, bestI - radius); i < Math.min(neurony.length, bestI + radius + 1); i++) {
	            for (int j = Math.max(0, bestJ - radius); j < Math.min(neurony[i].length, bestJ + radius + 1); j++) {
	                double d = Math.hypot(bestI - i, bestJ - j);
	                if (d < S) {
	                    Vec2D diff = Vec2D.sub(wejscia, neurony[i][j]);
	                    neurony[i][j].add(diff.mul(eta * (1 - d / S)));
	                }
	            }
	        }
        }else {
        	double minDist = dist2(chain[0], wejscia);
            for (int i = 0; i < chain.length; i++) {
            	double d = dist2(chain[i], wejscia);
            	if (d < minDist) {
            		minDist = d; bestI = i;
            	}
                
            }
            int radius = (int) S;
            for (int i = Math.max(0, bestI - radius); i < Math.min(chain.length, bestI + radius + 1); i++) {
                double d = Math.abs(bestI - i);
                if (d < S) {
                    Vec2D diff = Vec2D.sub(wejscia, chain[i]);
                    chain[i].add(diff.mul(eta * (1 - d / S)));
                }
            }
        }
        
        eta *= epsEta;
        S *= epsS;
        return eta>0.001;
    }

    private double dist2(Vec2D a, Vec2D b) {
        double dx = a.x - b.x, dy = a.y - b.y;
        return dx*dx + dy*dy;
    }
    public void reset() {
    	S=deff_s*0.7;
    	eta=def_eta*0.9;
    }
}

class Vec2D {
    double x, y;
    public Vec2D(double ax, double ay) { x = ax; y = ay; }
    public static Vec2D sub(Vec2D a, Vec2D b) {
        return new Vec2D(a.x - b.x, a.y - b.y);
    }
    public Vec2D mul(double m) { x *= m; y *= m; return this; }
    public Vec2D add(Vec2D v) { x += v.x; y += v.y; return this; }
}
