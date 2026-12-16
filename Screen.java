import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;

public class Screen extends JPanel implements KeyListener{
    
    private int[] screenSize = new int[] {1280,720};
    private float scale;
    private Lattice lat;
    private Vector[] basis;
    private float yCoord;

    public Screen(Lattice lattice, Vector[] basis){
        setFocusable(true);
        addKeyListener(this);

        scale = 100;
        lat = lattice;
        this.basis = basis.clone();
        yCoord = 0;
    }

    public Dimension getPreferredSize(){
        return new Dimension(screenSize[0], screenSize[1]);
    }

    public void paintComponent(Graphics g){
        super.paintComponent(g);

        for(int i =0;i<screenSize[0];i++){
            for(int j=0;j<screenSize[1];j++){
                //every point on screen
                Vector worldPoint = screenToWorldSpace(new int[] {i,j}, yCoord);

                float pointVal = lat.getPointVal(worldPoint);
                if(!Float.isNaN(pointVal)){
                    g.setColor(getColor(pointVal));
                    g.fillRect(i,j,1,1);
                }
            }
        }
        //grid
        /*ArrayList<Vector> grid = lat.boundaryPts();
        g.setColor(Color.BLACK);
        for(Vector each : grid){
            int[] screenPoint = worldToScreenSpace(each);
            g.fillRect(screenPoint[0], screenPoint[1], 1, 1);
        }*/

        //paint visiting order
        /*ArrayList<Vector> order = lat.gridPoints();
        int i=0;
        for(Vector each : order){
            if(each.y() != 0){
                int[] screenPoint = worldToScreenSpace(each);
                g.setColor(getColorGreyscale(1f*i/order.size()));
                g.fillRect(screenPoint[0], screenPoint[1], 2, 2);
                i++;
            }
        }*/
    }

    @Override 
    public void keyReleased(KeyEvent k){
    
    }
    @Override 
    public void keyPressed(KeyEvent k){
        float inc = 0.01f;
        if(k.getKeyCode() == KeyEvent.VK_EQUALS){
            yCoord += inc;
        }else if(k.getKeyCode() == KeyEvent.VK_MINUS){
            yCoord -= inc;
        }
        repaint();
    }
    @Override 
    public void keyTyped(KeyEvent k){

    }

    private Color getColor(float val){
        return new Color(val, 0, 1-val);
    }
    private Color getColorGreyscale(float val){
        return new Color(val, val, val);
    }

    public Vector screenToWorldSpace(int[] point, float normLoc){
        Vector xComp = Vector.mult(basis[0], (point[0]-screenSize[0]/2)/scale);
        Vector yComp = Vector.mult(basis[1], -(point[1]-screenSize[1]/2)/scale);
        Vector zComp = Vector.mult(Vector.cross(basis[0], basis[1]).normalized(), normLoc);
        return Vector.sum(Vector.sum(xComp,yComp,zComp));
    }
    public int[] worldToScreenSpace(Vector point){
        return new int[] {(int)(Vector.dot(basis[0], point)*scale+screenSize[0]/2), (int)(-Vector.dot(basis[1], point)*scale+screenSize[1]/2)};
    }
}
