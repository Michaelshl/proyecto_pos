package com.pos.venta;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

// El código QR que acompaña a la factura impresa. Es una referencia interna con el número, la fecha y el total:
// no lleva datos del cliente (cualquiera que vea el papel puede leerlo) y NO es el QR de la factura electrónica.
public final class CodigoQr {

    private static final int LADO_PIXELES = 160;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private CodigoQr() {
    }

    static String contenido(Venta venta) {
        BigDecimal total = venta.getTotal().setScale(2, RoundingMode.HALF_UP);
        return "Factura " + venta.getNumeroFactura()
                + "\nFecha: " + venta.getFecha().format(FECHA)
                + "\nTotal: " + total.toPlainString()
                + "\nReferencia interna";
    }

    // La imagen va dentro de la respuesta como "data:image/png;base64,...": así la pantalla la muestra sin otra
    // petición y con las mismas reglas de acceso de la venta.
    static String imagen(Venta venta) {
        try (ByteArrayOutputStream png = new ByteArrayOutputStream()) {
            BitMatrix matriz = new QRCodeWriter().encode(contenido(venta), BarcodeFormat.QR_CODE,
                    LADO_PIXELES, LADO_PIXELES);
            MatrixToImageWriter.writeToStream(matriz, "PNG", png);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(png.toByteArray());
        } catch (WriterException e) {
            throw new IllegalStateException("No se pudo generar el código QR", e);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo generar el código QR", e);
        }
    }
}
