package icai.dtc.isw;

import java.util.List;

// forma de generar un outfit a partir de las prendas del armario.

public interface GeneradorOutfit {

    // devuelve las prendas del outfit generado, o una lista vacia si no se puede generar ninguno
    List<Prenda> generar(List<Prenda> armario);

    // nombre de la forma de generar, para mostrarlo en la ventana
    String getNombre();
}