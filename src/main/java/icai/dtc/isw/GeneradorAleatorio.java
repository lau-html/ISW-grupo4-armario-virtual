package icai.dtc.isw;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

//  genera un outfit al azar.
// Usa la categoria de TipoPrenda para que la combinacion tenga sentido:
// siempre una prenda superior y una inferior, calzado si hay, y a veces un accesorio
public class GeneradorAleatorio implements GeneradorOutfit {

    private final Random random;

    public GeneradorAleatorio() {
        this(new Random());
    }

    // constructor para los tests: con una semilla fija el resultado siempre es el mismo
    public GeneradorAleatorio(Random random) {
        this.random = random;
    }

    @Override
    public List<Prenda> generar(List<Prenda> armario) {
        List<Prenda> superiores = filtrar(armario, CategoriaPrenda.SUPERIOR);
        List<Prenda> inferiores = filtrar(armario, CategoriaPrenda.INFERIOR);
        List<Prenda> calzado = filtrar(armario, CategoriaPrenda.CALZADO);
        List<Prenda> accesorios = filtrar(armario, CategoriaPrenda.ACCESORIO);

        List<Prenda> outfit = new ArrayList<>();
        if (superiores.isEmpty() || inferiores.isEmpty()) {
            return outfit; // sin parte de arriba y de abajo no hay outfit
        }
        outfit.add(elegir(superiores));
        outfit.add(elegir(inferiores));
        if (!calzado.isEmpty()) {
            outfit.add(elegir(calzado));
        }
        if (!accesorios.isEmpty() && random.nextBoolean()) { // el accesorio solo a veces
            outfit.add(elegir(accesorios));
        }
        return outfit;
    }

    @Override
    public String getNombre() {
        return "Aleatorio";
    }

    // prendas del armario de una categoria (superior, inferior...)
    private List<Prenda> filtrar(List<Prenda> armario, CategoriaPrenda categoria) {
        List<Prenda> resultado = new ArrayList<>();
        if (armario == null) {
            return resultado;
        }
        for (Prenda prenda : armario) {
            if (prenda.getTipoPrenda().getCategoria() == categoria) {
                resultado.add(prenda);
            }
        }
        return resultado;
    }

    private Prenda elegir(List<Prenda> lista) {
        return lista.get(random.nextInt(lista.size()));
    }
}