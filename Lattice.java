import java.util.HashSet;
import java.util.ArrayList;

public class Lattice {

    private float[][][] allPoints;
    private HashSet<Vector> boundaryPoints;
    private ArrayList<Vector> visitingOrder;
    private final float Spacing;
    private final Shape Shape;
    
    //size must be odd for now
    public Lattice(Vector size, float spacing, Shape shape, Lattice initGuess){
        Spacing = spacing;
        Shape = shape;
        boundaryPoints = new HashSet<>();

        allPoints = new float[(int)size.x()][(int)size.y()][(int)size.z()];

        trimPoints(shape);
        setupBoundaryPoints(shape);
        setUpRounds();
        addInitialGuess(initGuess);
    }
    public Lattice(Vector size, float spacing, Shape shape){
        this.Spacing = spacing;
        Shape = shape;
        boundaryPoints = new HashSet<>();

        allPoints = new float[(int)size.x()][(int)size.y()][(int)size.z()];

        trimPoints(shape);
        setupBoundaryPoints(shape);
        setUpRounds();
    }

    /*
    takes in point in real space
    */
    public float getPointVal(Vector pR){
        Vector p = realToFakeSpace(pR);
        for(int i=0;i<3;i++){
            if(p.get(i) < 0 || p.get(i) > allPointsSize(i)-1){
                return Float.NaN;
            }
        }
        ArrayList<Vector> adjacents = new ArrayList<>();

        Vector pRound = new Vector(Math.floor(p.x()),Math.floor(p.y()),Math.floor(p.z()));
        for(int dx=0;dx<2;dx++){
            for(int dy=0;dy<2;dy++){
                for(int dz=0;dz<2;dz++){
                    Vector newV = Vector.sum(pRound, new Vector(dx,dy,dz));
                    adjacents.add(newV);
                }
            }
        }

        //exit if adjacents don't exist
        for(Vector each : adjacents){
            if(Float.isNaN(valueOf(each))){
                if(Shape.isInside(pR)){
                    return Shape.boundaryValue(pR);
                }
                return Float.NaN;
            }
        }

        //interpolate
        Vector dP = Vector.dif(p, pRound);

        ArrayList<Float> zAvgs = new ArrayList<>();
        ArrayList<Float> yAvgs = new ArrayList<>();
        for(int i=0;i<4;i++){
            float z0Val = valueOf(adjacents.get(2*i));
            float m = valueOf(adjacents.get(2*i+1))-z0Val;
            zAvgs.add(z0Val + m*dP.z());
        }
        for(int i=0;i<2;i++){
            float y0Val = zAvgs.get(2*i);
            float m = zAvgs.get(2*i+1) - y0Val;
            yAvgs.add(y0Val + m*dP.y());
        }
        float x0Val = yAvgs.get(0);
        float m = yAvgs.get(1) - x0Val;
        return x0Val + m*dP.x();
    }

    /*
    removes all points that aren't in the shape
    */
    private void trimPoints(Shape shape){
        for(int i=0;i<allPoints.length;i++){
            for(int j=0;j<allPoints.length;j++){
                for(int k=0;k<allPoints.length;k++){
                    if(!shape.isInside(realSpace(new Vector(i,j,k)))){
                        allPoints[i][j][k] = Float.NaN;
                    }
                }
            }
        }
    }


    private void setupBoundaryPoints(Shape shape){
        for(int i=0;i<allPoints.length;i++){
            for(int j=0;j<allPoints.length;j++){
                for(int k=0;k<allPoints.length;k++){
                    if(Float.isNaN(allPoints[i][j][k])){
                        continue;
                    }
                    Vector each = new Vector(i,j,k);
                    if(getAdj(each).size() < 6){
                    allPoints[i][j][k] = shape.boundaryValue(realSpace(each));
                    boundaryPoints.add(each);
                    }
                }
            }
        }
    }

    

    public void relax(float changeThreshold, int maxRounds, Screen sc){
        setUpRounds();
        for(int i=0;i<maxRounds;i++){
            float change = relaxOneRound();
            sc.repaint();
            System.out.println(change);
            if(change <= changeThreshold){
                System.out.println("Broke at "+i);
                break;
            }
        }
    }
    public void relax(float changeThreshold, int maxRounds){
        for(int i=0;i<maxRounds;i++){
            float change = relaxOneRound();
            System.out.println(change);
            if(change <= changeThreshold){
                System.out.println("Broke at "+i);
                break;
            }
        }
    }

    /*
    relaxes all points in the lattice, returns the largest change of value in a point in that round
    */
    private float relaxOneRound(){
        float maxChangeThisRound = 0;
        for(int i=0;i<visitingOrder.size();i++){
            float change = relaxPoint(visitingOrder.get(i));
            if(change > maxChangeThisRound){
                maxChangeThisRound = change;
            }
        }
        return maxChangeThisRound;
    }

    /*
    relaxes a single point that's it,  returns the change in value of that point
    */
    private float relaxPoint(Vector p){
        if(boundaryPoints.contains(p)){
            return 0;
        }
        float prevVal = valueOf(p);
        float adjValsSum = 0;
        ArrayList<Vector> adj = getAdj(p);
        for(Vector each : adj){
            adjValsSum += valueOf(each);
        }
        allPoints[(int)p.x()][(int)p.y()][(int)p.z()] = adjValsSum/6;
        return Math.abs(prevVal-adjValsSum/6);
    }

    private void setUpRounds(){
        //decide the visiting order
        boolean[][][] seenPoints = new boolean[allPointsSize(0)][allPointsSize(1)][allPointsSize(2)];
        visitingOrder = new ArrayList<>();
        for(Vector b : boundaryPoints){
            seenPoints[(int)b.x()][(int)b.y()][(int)b.z()] = true;
            ArrayList<Vector> adj = getAdj(b);
            for(Vector each : adj){
                if(!seenPoints[(int)each.x()][(int)each.y()][(int)each.z()] && !boundaryPoints.contains(each)){
                    visitingOrder.add(each);
                    seenPoints[(int)each.x()][(int)each.y()][(int)each.z()] = true;
                }
            }
        }
        for(int i=0;i<visitingOrder.size();i++){
            ArrayList<Vector> adj = getAdj(visitingOrder.get(i));
            for(Vector each : adj){
                if(!seenPoints[(int)each.x()][(int)each.y()][(int)each.z()]){
                    visitingOrder.add(each);
                    seenPoints[(int)each.x()][(int)each.y()][(int)each.z()] = true;
                }
            }
        }

        //set all points to a guess
        /*float avgVal = 0;
        for(Vector each : boundaryPoints){
            avgVal += valueOf(each);
        }
        avgVal /= boundaryPoints.size();
        for(Vector each : visitingOrder){
            allPoints[(int)each.x()][(int)each.y()][(int)each.z()] = avgVal;
        }*/

        System.out.println("done setting up: "+visitingOrder.size());
    }

    private void addInitialGuess(Lattice lat){
        for(Vector each : visitingOrder){
            float guessVal = lat.getPointVal(realSpace(each));
            if(!Float.isNaN(guessVal)){
                allPoints[(int)each.x()][(int)each.y()][(int)each.z()] = guessVal;
            }
        }
    }

    /*
    returns an array of adjacent points that are in allpoints
    */
    private ArrayList<Vector> getAdj(Vector p){
        ArrayList<Vector> list = new ArrayList<>();
        for(int i = 0; i<3;i++){
            Vector pm = p.clone();
            pm.set(i, pm.get(i) - 1);
            if(pm.get(i) < 0 || pm.get(i) >= allPointsSize(i)){
                System.out.println("Grid too small on "+i);
            }
            if(!Float.isNaN(valueOf(pm))){
                list.add(pm);
            }
            Vector pp = p.clone();
            pp.set(i, pp.get(i) + 1);
            if(pp.get(i) < 0 || pp.get(i) >= allPointsSize(i)){
                System.out.println("Grid too small on "+i);
            }
            if(!Float.isNaN(valueOf(pp))){
                list.add(pp);
            }
        }
        return list;
    }

    /*
    get the value in fake space
    */
    private float valueOf(Vector p){
        return allPoints[(int)p.x()][(int)p.y()][(int)p.z()];
    }
    /*
    takes in fake space, returns real space
    */
    private ArrayList<Vector> realSpace(Iterable<Vector> list){
        ArrayList<Vector> transformedPts = new ArrayList<>();
        for(Vector each : list){
            Vector offset = new Vector(-(allPoints.length-1)/2+each.x(), -(allPoints[0].length-1)/2+each.y(),-(allPoints[0][0].length-1)/2+each.z());
            transformedPts.add(Vector.mult(offset, Spacing));
        }
        return transformedPts;
    }
    private Vector realSpace(Vector p){
        Vector offset = new Vector(-(allPoints.length-1)/2+p.x(), -(allPoints[0].length-1)/2+p.y(),-(allPoints[0][0].length-1)/2+p.z());
        return Vector.mult(offset, Spacing);
    }

    private Vector realToFakeSpace(Vector p){
        Vector pNormalized = Vector.mult(p, 1/Spacing);
        return new Vector((allPoints.length-1)/2+pNormalized.x(), (allPoints[0].length-1)/2+pNormalized.y(),(allPoints[0][0].length-1)/2+pNormalized.z());
    }

    private int allPointsSize(int dir){
        if(dir == 0){
            return allPoints.length;
        }else if(dir == 1){
            return allPoints[0].length;
        }else if(dir == 2){
            return allPoints[0][0].length;
        }
        return -1;
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Vector> gridPoints(){
        return realSpace((ArrayList<Vector>)visitingOrder.clone());
    }
    @SuppressWarnings("unchecked")
    public ArrayList<Vector> boundaryPts(){
        return realSpace((HashSet<Vector>)boundaryPoints.clone());
    }

    @Override 
    public String toString(){
        return allPoints.toString();
    }
}


