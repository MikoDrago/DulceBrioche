package dulcebrioche;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class GenerarPDF {

    public static void generarRecibo(int idPedido, List<ItemCarrito> detalle, double total)
    {
        try
        {
            String carpeta =System.getProperty("user.home") + "\\Documents\\RecibosDulceBrioche";

            File directorio = new File(carpeta);

            if(!directorio.exists())
            {
                directorio.mkdirs();
            }

            String ruta = carpeta + "\\ReciboPedido_" + idPedido + ".pdf";

            Document documento = new Document();

            PdfWriter.getInstance(documento, new FileOutputStream(ruta));

            documento.open();

            Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD,18);

            Paragraph encabezado = new Paragraph("DULCE BRIOCHE",titulo);

            encabezado.setAlignment(Element.ALIGN_CENTER);

            documento.add(encabezado);

            documento.add(new Paragraph(" "));
            documento.add(new Paragraph("Pedido #" + idPedido));

            documento.add(new Paragraph("Cliente: "+ Sesion.nombreUsuario));

            documento.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(4);

            tabla.setWidthPercentage(100);

            tabla.addCell("Producto");
            tabla.addCell("Precio");
            tabla.addCell("Cantidad");
            tabla.addCell("Subtotal");

            for(ItemCarrito item : detalle)
            {
                tabla.addCell(item.Nombre);

                tabla.addCell("$"+String.format("%.2f",item.Precio));

                tabla.addCell(String.valueOf(item.Cantidad));

                tabla.addCell("$" +String.format("%.2f",item.getSubtotal()));
            }

            documento.add(tabla);

            documento.add(new Paragraph(" "));

            documento.add(new Paragraph("TOTAL: $"+ String.format("%.2f",total)));

            documento.add(new Paragraph("Estado: Pendiente"));

            documento.close();

            Desktop.getDesktop().open(new File(ruta));
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }

//* Reporte de compras de un cliente (uno o varios pedidos)
//* Cada fila de ventas: [IdPedido, Fecha, Estatus, Total, Productos]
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

            // Nombre de archivo sin caracteres que Windows no permite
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

            tabla.addCell("Pedido");
            tabla.addCell("Fecha");
            tabla.addCell("Estatus");
            tabla.addCell("Productos");
            tabla.addCell("Total");

            double totalGeneral = 0;

            for(String[] venta : ventas)
            {
                tabla.addCell("#" + venta[0]);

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