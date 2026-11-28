package model;

/**
 * BunkerCore
 * Markas pusat Kelenjar Getah Bening (Lymph Node) di tengah arena map.
 * Merupakan tempat asal spawn Komandan Sel Imun dan minion-minion kawan.
 */
public class BunkerCore extends GameObject {

    public BunkerCore(double x, double y) {
        super(x - 38, y - 38, 76, 76, 0); // Stasioner di tengah map
    }
}

