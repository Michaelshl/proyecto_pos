package com.pos.venta;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class CodigoQrTest {

    private Venta venta() {
        Venta v = new Venta();
        v.setNumeroFactura(327635310001L);
        v.setFecha(LocalDateTime.of(2026, 11, 28, 9, 5));
        v.setTotal(new BigDecimal("13500"));
        v.setCajeroCedula("1000000002");
        v.setClienteDocumento("1010101010");
        return v;
    }

    @Test
    void alEscanearloSeLeeElNumeroLaFechaYElTotalYNingunDatoDePersonas() throws Exception {
        String imagen = CodigoQr.imagen(venta());

        assertTrue(imagen.startsWith("data:image/png;base64,"));
        byte[] png = Base64.getDecoder().decode(imagen.substring(imagen.indexOf(',') + 1));
        String leido = new MultiFormatReader().decode(new BinaryBitmap(new HybridBinarizer(
                new BufferedImageLuminanceSource(ImageIO.read(new ByteArrayInputStream(png)))))).getText();

        assertEquals("Factura 327635310001\nFecha: 28/11/2026 09:05\nTotal: 13500.00\nReferencia interna", leido);
        assertFalse(leido.contains("1010101010"));
        assertFalse(leido.contains("1000000002"));
    }
}
