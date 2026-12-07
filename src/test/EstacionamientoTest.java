package test;

import factory.ComprobanteFactory;
import model.Tarifa;
import model.Ticket;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.HashUtil;
import strategy.BoletoPerdidoStrategy;
import strategy.CalculoTarifaStrategy;
import strategy.TarifaEstandarStrategy;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Suite de pruebas unitarias para validar los componentes críticos del sistema:
 * Cifrado SHA-1 (RNF-02), Patrón Strategy (RF-03/RF-06) y Patrón Factory Method (CU-04).
 *
 * @author Vicente Soto García
 * @version 1.0
 */
public class EstacionamientoTest {

    @Test
    @DisplayName("Validar cifrado hexadecimal SHA-1 de 40 caracteres (RNF-02)")
    void testCifradoSHA1() {
        String hashAdmin = HashUtil.sha1("admin123");
        assertNotNull(hashAdmin);
        assertEquals(40, hashAdmin.length(), "El hash SHA-1 debe tener exactamente 40 caracteres.");
        assertEquals("f865b53623b121fd34ee5426c792e5c33af8c227", hashAdmin.toLowerCase());
    }

    @Test
    @DisplayName("Strategy: Estancia dentro de minutos de gracia debe cobrar $0.00")
    void testTarifaDentroDeTolerancia() {
        Tarifa tarifaAuto = new Tarifa(1L, "Automóvil", 20.0, 5.0, 15, 150.0, true);
        CalculoTarifaStrategy estrategia = new TarifaEstandarStrategy();

        LocalDateTime ingreso = LocalDateTime.of(2026, 11, 26, 10, 0);
        LocalDateTime salida = LocalDateTime.of(2026, 11, 26, 10, 14); // 14 minutos

        double monto = estrategia.calcularMonto(ingreso, salida, tarifaAuto);
        assertEquals(0.0, monto, 0.01);
    }

    @Test
    @DisplayName("Strategy: Estancia de 1 hora y 20 minutos cobra 1 hora + 2 fracciones")
    void testTarifaHoraYFracciones() {
        Tarifa tarifaAuto = new Tarifa(1L, "Automóvil", 20.0, 5.0, 15, 150.0, true);
        CalculoTarifaStrategy estrategia = new TarifaEstandarStrategy();

        LocalDateTime ingreso = LocalDateTime.of(2026, 11, 26, 10, 0);
        LocalDateTime salida = LocalDateTime.of(2026, 11, 26, 11, 20); // 80 min = 60 min + 2 bloques de 15 min

        double monto = estrategia.calcularMonto(ingreso, salida, tarifaAuto);
        assertEquals(30.0, monto, 0.01); // $20.00 + (2 * $5.00) = $30.00
    }

    @Test
    @DisplayName("Strategy: Boleto perdido aplica tarifa fija de penalización (RF-06)")
    void testTarifaBoletoPerdido() {
        Tarifa tarifaAuto = new Tarifa(1L, "Automóvil", 20.0, 5.0, 15, 150.0, true);
        CalculoTarifaStrategy estrategia = new BoletoPerdidoStrategy();

        LocalDateTime ingreso = LocalDateTime.of(2026, 11, 26, 10, 0);
        LocalDateTime salida = LocalDateTime.of(2026, 11, 26, 10, 5);

        double monto = estrategia.calcularMonto(ingreso, salida, tarifaAuto);
        assertEquals(150.0, monto, 0.01);
    }

    @Test
    @DisplayName("Factory Method: Generación correcta de ticket de entrada y recibo de salida (CU-04)")
    void testComprobanteFactory() {
        Ticket ticket = new Ticket();
        ticket.setFolio("TCK-20261126-100000");
        ticket.setPlaca("GTO-999-A");
        ticket.setTipoVehiculo("Automóvil");
        ticket.setCajonAsignado(7);
        ticket.setFechaIngreso(LocalDateTime.of(2026, 11, 26, 10, 0));
        ticket.setFechaSalida(LocalDateTime.of(2026, 11, 26, 11, 0));
        ticket.setMontoTotal(20.0);
        ticket.setEstado("PAGADO");

        String boletoEntrada = ComprobanteFactory.crearComprobante(ticket, ComprobanteFactory.TIPO_ENTRADA);
        String reciboSalida = ComprobanteFactory.crearComprobante(ticket, ComprobanteFactory.TIPO_SALIDA);

        assertTrue(boletoEntrada.contains("TICKET DE INGRESO"));
        assertTrue(boletoEntrada.contains("GTO-999-A"));
        assertTrue(reciboSalida.contains("COMPROBANTE DE PAGO"));
        assertTrue(reciboSalida.contains("$20.00 MXN"));
    }
}