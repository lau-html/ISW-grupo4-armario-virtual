package icai.dtc.isw;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;


class GeneradorAleatorioTest {

    private Prenda prenda(int id, String tipo) {
        return new Prenda(id, "Prenda " + id, tipo, "Negro", "", "Casual", "Zara", "Verano");
    }

    private long contar(List<Prenda> outfit, CategoriaPrenda categoria) {
        return outfit.stream().filter(p -> p.getTipoPrenda().getCategoria() == categoria).count();
    }

    @Test
    void sinParteDeArribaOAbajoDevuelveListaVacia() {
        GeneradorOutfit generador = new GeneradorAleatorio(new Random(1));
        assertTrue(generador.generar(List.of(prenda(1, "Camiseta"), prenda(2, "Calzado"))).isEmpty());
        assertTrue(generador.generar(List.of(prenda(1, "Falda"))).isEmpty());
        assertTrue(generador.generar(new ArrayList<>()).isEmpty());
        assertTrue(generador.generar(null).isEmpty());
    }

    @Test
    void siempreTieneUnaPrendaDeArribaYUnaDeAbajo() {
        List<Prenda> armario = List.of(prenda(1, "Camiseta"), prenda(2, "Jersey"), prenda(3, "Pantalón"),
                prenda(4, "Falda"), prenda(5, "Calzado"), prenda(6, "Bolso"), prenda(7, "Vestido"), prenda(8, "Chaqueta"));
        GeneradorOutfit generador = new GeneradorAleatorio(new Random(42));
        for (int i = 0; i < 200; i++) { // muchas veces porque es aleatorio
            List<Prenda> outfit = generador.generar(armario);
            assertEquals(1, contar(outfit, CategoriaPrenda.SUPERIOR));
            assertEquals(1, contar(outfit, CategoriaPrenda.INFERIOR));
            assertEquals(1, contar(outfit, CategoriaPrenda.CALZADO)); // hay calzado en el armario
            assertTrue(contar(outfit, CategoriaPrenda.ACCESORIO) <= 1);
        }
    }

    @Test
    void noUsaVestidosAbrigosNiOtros() {
        // el creador de outfits solo admite superior, inferior, calzado y accesorios
        List<Prenda> armario = List.of(prenda(1, "Camiseta"), prenda(2, "Pantalón"),
                prenda(3, "Vestido"), prenda(4, "Abrigo/Cazadora"), prenda(5, "Otro"));
        GeneradorOutfit generador = new GeneradorAleatorio(new Random(7));
        for (int i = 0; i < 50; i++) {
            List<Prenda> outfit = generador.generar(armario);
            assertEquals(0, contar(outfit, CategoriaPrenda.CUERPO_ENTERO));
            assertEquals(0, contar(outfit, CategoriaPrenda.ABRIGO));
            assertEquals(0, contar(outfit, CategoriaPrenda.OTRO));
        }
    }

    @Test
    void sinCalzadoNiAccesoriosSoloArribaYAbajo() {
        GeneradorOutfit generador = new GeneradorAleatorio(new Random(3));
        List<Prenda> outfit = generador.generar(List.of(prenda(1, "Top"), prenda(2, "Falda")));
        assertEquals(2, outfit.size());
    }

    @Test
    void tieneNombreDeEstrategia() {
        assertEquals("Aleatorio", new GeneradorAleatorio().getNombre());
    }
}