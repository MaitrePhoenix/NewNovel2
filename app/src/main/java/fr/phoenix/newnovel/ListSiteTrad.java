package fr.phoenix.newnovel;

import java.util.ArrayList;
import java.util.List;

import fr.phoenix.newnovel.objet.SiteTrad;
import fr.phoenix.newnovel.sitetrad.Chireads;
import fr.phoenix.newnovel.sitetrad.NovelDeGlace;
import fr.phoenix.newnovel.sitetrad.NovelFrance;

public class ListSiteTrad {
    public static final List<SiteTrad> listSiteTrad = new ArrayList<>();

    static {
        listSiteTrad.add(new Chireads());
        listSiteTrad.add(new NovelDeGlace());
        listSiteTrad.add(new NovelFrance());
    }

    public static SiteTrad getSiteTrad(String nom) {
        for (SiteTrad site : listSiteTrad) {
            if (site.getNom().equals(nom)) {
                return site;
            }
        }
        return null;
    }
}
