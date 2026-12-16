import javax.swing.JFrame;

public class Runner{
    

    public static void main(String[] args){
        Cone c = new Cone(3,1,Vector.zero());

        Lattice guess = new Lattice(new Vector(101,101,101), .1f, c);
        guess.relax(0.001f, 100000);

        Lattice lat = new Lattice(new Vector(301,301,301), 0.03f, c, guess);

        JFrame frame = new JFrame("Screen");
        Screen sc = new Screen(lat, new Vector[] {new Vector(1,0,0), new Vector(0,0,1)});
        frame.add(sc);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);

        lat.relax(0.00000001f, 1000000, sc);
    }
}