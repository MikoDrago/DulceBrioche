package dulcebrioche;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Image;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class GenerarPDF {

    public static void generarRecibo(String clavePedido, List<ItemCarrito> detalle, double total)
    {
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        generarRecibo(clavePedido, detalle, total, fecha);
    }

    // Recibo de un pedido ya hecho (Perfil): se usa la fecha guardada del pedido
    public static void generarRecibo(String clavePedido, List<ItemCarrito> detalle, double total, String fecha)
    {
        try
        {
            String carpeta =System.getProperty("user.home") + "\\Documents\\RecibosDulceBrioche";
            File directorio = new File(carpeta);
            if(!directorio.exists())
            {
                directorio.mkdirs();
            }

            String ruta = carpeta + "\\ReciboPedido_" + clavePedido + ".pdf";

            Font fTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);
            Font fSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font fNormal = FontFactory.getFont(FontFactory.HELVETICA, 9);
            Font fNegrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
            Font fClave = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 22);
            Font fTotal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);

            float ancho = 226;
            float margen = 12;

            // Todo el recibo va en una tabla de una columna para poder medir su altura
            PdfPTable recibo = new PdfPTable(1);
            recibo.setTotalWidth(ancho - margen * 2);
            recibo.setLockedWidth(true);

            URL urlLogo = GenerarPDF.class.getResource("recursos/logo.png");
            if(urlLogo != null)
            {
                Image logo = Image.getInstance(urlLogo);
                logo.scaleToFit(85, 85);
                PdfPCell celdaLogo = new PdfPCell(logo, false);
                celdaLogo.setBorder(Rectangle.NO_BORDER);
                celdaLogo.setHorizontalAlignment(Element.ALIGN_CENTER);
                celdaLogo.setPaddingBottom(4);
                recibo.addCell(celdaLogo);
            }

            recibo.addCell(celdaTexto("DULCE BRIOCHE", fTitulo, Element.ALIGN_CENTER, 0));
            recibo.addCell(celdaTexto("Repostería Fina", fSubtitulo, Element.ALIGN_CENTER, 6));
            recibo.addCell(celdaTexto("Tel: 6182814172", fNormal, Element.ALIGN_CENTER, 0));
            recibo.addCell(celdaTexto("DulceBrioche@gmail.com", fNormal, Element.ALIGN_CENTER, 4));
            recibo.addCell(celdaTexto("Av. Primavera 123, Fracc. Jardines del Sol", fNormal, Element.ALIGN_CENTER, 0));
            recibo.addCell(celdaTexto("Durango, Dgo. México", fNormal, Element.ALIGN_CENTER, 0));
            recibo.addCell(celdaSeparador());

            recibo.addCell(celdaTexto("Clave de Pedido", fNegrita, Element.ALIGN_CENTER, 2));
            recibo.addCell(celdaTexto(clavePedido, fClave, Element.ALIGN_CENTER, 2));
            recibo.addCell(celdaSeparador());

            String correo = (Sesion.correo == null || Sesion.correo.isEmpty()) ? "-" : Sesion.correo;
            recibo.addCell(celdaDato("Cliente: ", Sesion.nombreUsuario, fNegrita, fNormal));
            recibo.addCell(celdaDato("Correo: ", correo, fNegrita, fNormal));
            recibo.addCell(celdaDato("Fecha: ", formatearFecha(fecha), fNegrita, fNormal));
            recibo.addCell(celdaSeparador());

            recibo.addCell(celdaTexto("DETALLE DEL PEDIDO", fNegrita, Element.ALIGN_LEFT, 4));

            PdfPTable tabla = new PdfPTable(3);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{16, 54, 30});

            tabla.addCell(celdaTabla("Cant", fNegrita, Element.ALIGN_CENTER));
            tabla.addCell(celdaTabla("Producto", fNegrita, Element.ALIGN_LEFT));
            tabla.addCell(celdaTabla("Importe", fNegrita, Element.ALIGN_RIGHT));

            for(ItemCarrito item : detalle)
            {
                tabla.addCell(celdaTabla(String.valueOf(item.Cantidad), fNormal, Element.ALIGN_CENTER));
                tabla.addCell(celdaTabla(item.Nombre, fNormal, Element.ALIGN_LEFT));
                tabla.addCell(celdaTabla("$" + String.format("%.2f", item.getSubtotal()), fNormal, Element.ALIGN_RIGHT));
            }

            PdfPCell celdaDetalle = new PdfPCell(tabla);
            celdaDetalle.setBorder(Rectangle.NO_BORDER);
            recibo.addCell(celdaDetalle);
            recibo.addCell(celdaSeparador());

            recibo.addCell(celdaTexto("TOTAL: $" + String.format("%.2f", total), fTotal, Element.ALIGN_RIGHT, 0));
            recibo.addCell(celdaSeparador());

            recibo.addCell(celdaTexto("Gracias por elegir DULCE BRIOCHE", fNegrita, Element.ALIGN_CENTER, 4));
            recibo.addCell(celdaTexto("Conserve esta clave para dar seguimiento a su pedido.", fNormal, Element.ALIGN_CENTER, 0));

            // La hoja mide lo mismo que el contenido: siempre cabe en una sola pagina
            float alto = recibo.getTotalHeight() + margen * 2;

            Document documento = new Document(new Rectangle(ancho, alto), margen, margen, margen, margen);
            PdfWriter.getInstance(documento, new FileOutputStream(ruta));
            documento.open();
            documento.add(recibo);
            documento.close();
            Desktop.getDesktop().open(new File(ruta));
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
    private static String formatearFecha(String fecha)
    {
        try
        {
            Date d = new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(fecha);
            return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(d);
        }
        catch(Exception e)
        {
            return fecha;
        }
    }

    private static PdfPCell celdaTexto(String texto, Font fuente, int alineacion, float espacioAbajo)
    {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setHorizontalAlignment(alineacion);
        celda.setPadding(1);
        celda.setPaddingBottom(1 + espacioAbajo);
        return celda;
    }

    private static PdfPCell celdaDato(String etiqueta, String valor, Font fEtiqueta, Font fValor)
    {
        Phrase frase = new Phrase();
        frase.add(new Chunk(etiqueta, fEtiqueta));
        frase.add(new Chunk(valor, fValor));
        PdfPCell celda = new PdfPCell(frase);
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setPadding(1);
        return celda;
    }

    // Linea punteada que separa las secciones del ticket
    private static PdfPCell celdaSeparador()
    {
        PdfPCell celda = new PdfPCell(new Phrase("- - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - -",
                FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY)));
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        celda.setPaddingTop(3);
        celda.setPaddingBottom(5);
        return celda;
    }

    private static PdfPCell celdaTabla(String texto, Font fuente, int alineacion)
    {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setHorizontalAlignment(alineacion);
        celda.setBorderColor(BaseColor.LIGHT_GRAY);
        celda.setPadding(3);
        return celda;
    }
//* [IdPedido, Fecha, Estatus, Total, Productos]
    public static void generarReporteVentasCliente(String nombreCliente, List<String[]> ventas)
    {
        try
        {
            String carpeta =System.getProperty("user.home") + "\\Documents\\RecibosDulceBrioche";
            File directorio = new File(carpeta);
            if(!directorio.exists())
            {
                directorio.mkdirs();
            }

            String nombreArchivo = nombreCliente.replaceAll("[^a-zA-Z0-9_-]", "_");
            String ruta = carpeta + "\\Ventas_" + nombreArchivo + "_" + System.currentTimeMillis() + ".pdf";
            Document documento = new Document();
            PdfWriter.getInstance(documento, new FileOutputStream(ruta));
            documento.open();
            Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD,18);
            Paragraph encabezado = new Paragraph("DULCE BRIOCHE",titulo);
            encabezado.setAlignment(Element.ALIGN_CENTER);
            documento.add(encabezado);
            Paragraph subtitulo = new Paragraph("Reporte de compras", FontFactory.getFont(FontFactory.HELVETICA,12));
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            documento.add(subtitulo);
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("Cliente: " + nombreCliente));
            documento.add(new Paragraph("Pedidos: " + ventas.size()));
            documento.add(new Paragraph(" "));
            PdfPTable tabla = new PdfPTable(5);
            tabla.setWidthPercentage(100);
            tabla.setWidths(new float[]{10, 20, 15, 40, 15});

            tabla.addCell("Clave");
            tabla.addCell("Fecha");
            tabla.addCell("Estatus");
            tabla.addCell("Productos");
            tabla.addCell("Total");
            double totalGeneral = 0;

            for(String[] venta : ventas)
            {
                tabla.addCell(venta[0]);
                tabla.addCell(venta[1]);
                tabla.addCell(venta[2]);
                tabla.addCell(venta[4]);

                double totalPedido = Double.parseDouble(venta[3]);
                tabla.addCell("$" + String.format("%.2f", totalPedido));
                totalGeneral += totalPedido;
            }

            documento.add(tabla);
            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("TOTAL: $"+ String.format("%.2f",totalGeneral)));
            documento.close();
            Desktop.getDesktop().open(new File(ruta));
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}