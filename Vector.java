public class Vector {
    private float[] components;

    public Vector(float... components){
        this.components = components.clone();
    }
    public Vector(double... components){
        this.components = new float[components.length];
        for(int i=0;i<components.length;i++){
            this.components[i] = (float)components[i];
        }
    }

    public float x(){
        return components[0];
    }
    public float y(){
        return components[1];
    }
    public float z(){
        return components[2];
    }
    public Vector clone(){
        return new Vector(components);
    }
    public Vector normalized(){
        if(mag() == 0){
            return new Vector(0,0,0);
        }
        return mult(this, 1/mag());
    }
    public float mag(){
        return (float)Math.sqrt(x()*x()+y()*y()+z()*z());
    }
    public float get(int index){
        return components[index];
    }
    public void set(int index, float val){
        components[index] = val;
    }


    public static Vector dif(Vector v1, Vector v2){
        return new Vector(v1.x()-v2.x(), v1.y()-v2.y(), v1.z()-v2.z());
    }
    public static Vector sum(Vector... vectors) {
        Vector v = Vector.zero();
        for(int i=0;i<3;i++){
            float sum = 0;
            for(Vector each : vectors){
                sum += each.get(i);
            }
            v.set(i, sum);
        }
        return v;
    }
    public static float dot(Vector v1, Vector v2){
        return v1.x()*v2.x()+v1.y()*v2.y()+v1.z()*v2.z();
    }
    public static Vector mult(Vector v, float f){
        return new Vector(v.x()*f, v.y()*f, v.z()*f);
    }
    public static float dist(Vector v1, Vector v2){
        return Vector.dif(v1, v2).mag();
    }
    public static Vector cross(Vector v1, Vector v2){
        return new Vector(v1.y()*v2.z()-v1.z()*v2.y(), v1.z()*v2.x()-v1.x()*v2.z(), v1.x()*v2.y()-v1.y()*v2.x());
    }
    public static Vector zero(){
        return new Vector(0,0,0);
    }

    public int[] toInt(){
        return new int[] {(int)x(), (int)y(), (int)z()};
    }
    public static Vector toVector(int[] a){
        return new Vector(a[0], a[1], a[2]);
    }


    @Override
    public String toString(){
        return String.format("(%s, %s, %s)", x(), y(), z());
    }

    @Override 
    public boolean equals(Object obj){
        Vector v = (Vector)obj;
        double tolerance = Math.pow(10,-5);
        return (Math.abs(x() - v.x()) < tolerance) && (Math.abs(y() - v.y()) < tolerance) && (Math.abs(z() - v.z()) < tolerance);
    }
    @Override 
    public int hashCode(){
        return String.format("%s,%s,%s",x(),y(),z()).hashCode();
    }
}