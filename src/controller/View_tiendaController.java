package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import modelo.Producto;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class View_tiendaController {

    @FXML 
    private TableView<Producto> tblProductos;
    @FXML 
    private TableColumn<Producto, String> colNombre;
    @FXML 
    private TableColumn<Producto, String> colPrecio;
    @FXML 
    private TableColumn<Producto, String> colStock;
    @FXML 
    private TextField txtCantidad;
    @FXML 
    private ListView<String> listViewCarrito;

    private List<Producto> listaProductos;  // lista real (se guarda/actualiza)
    private ObservableList<String> carrito = FXCollections.observableArrayList();

    private final String RUTA = "productos.dat";


    
    @FXML
    public void initialize() {
        cargarProductos();

        colNombre.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(data.getValue().getNombre()));

        colPrecio.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getPrecio())));

        colStock.setCellValueFactory(data -> 
            new javafx.beans.property.SimpleStringProperty(String.valueOf(data.getValue().getStock())));

        tblProductos.setItems(FXCollections.observableArrayList(listaProductos));
        listViewCarrito.setItems(carrito);
    }
    
    private List<Producto> leerProductos() {
    try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("productos.dat"))) {
        return (List<Producto>) ois.readObject();
    } catch (Exception e) {
        return new ArrayList<>();
        }
    }

    private void guardarProductos(List<Producto> productos) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("productos.dat"))) {
            oos.writeObject(productos);
        } catch (Exception e) {
            mostrarAlerta("error");
        }
    }   

    // Cargar productos 
    private void cargarProductos() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(RUTA))) {
            listaProductos = (List<Producto>) ois.readObject();
        } catch (Exception e) {
            listaProductos = new ArrayList<>();
            mostrarAlerta("No se pudo leer productos.dat");
        }
    }

    // Agregar al carrito
    @FXML
    public void agregar() {
        Producto seleccionado = tblProductos.getSelectionModel().getSelectedItem();
        int cantidad;
        cantidad = Integer.parseInt(txtCantidad.getText());
        if (seleccionado == null) {
            mostrarAlerta("Debe seleccionar un producto");
            return;
        }

        if (cantidad <= 0) {
            mostrarAlerta("Ingrese algo mayor a 0");
            return;
        }

        if (cantidad > seleccionado.getStock()) {
            mostrarAlerta("No hay stock");
            return;
        }

        carrito.add(seleccionado.getNombre() + " x" + cantidad);
        
        txtCantidad.clear();        
        
        seleccionado.setStock(seleccionado.getStock()-cantidad);
        
        
    }


    // Confirmar
    @FXML
    private void confirmar() {
        if (carrito.isEmpty()) {
            mostrarAlerta("El carrito está vacío");
            return;
        }
        double total = 0;
        
        
      
        // Generar ticket
        try (FileWriter fw = new FileWriter("ticket.txt")) {
            fw.write("----- TICKET DE COMPRA -----\n");
            for (String item : carrito) {
                fw.write(item + "\n");
            }
            fw.write("----------------------------\n");
            fw.write("TOTAL: $" + total + "\n");
        } catch (IOException e) {
            mostrarAlerta("No se pudo generar ticket");
            return;
        }

        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(RUTA))) {
            oos.writeObject(listaProductos);
        } catch (Exception e) {
            mostrarAlerta("No se pudo actualizar productos.dat");
            return;
        }

        carrito.clear();
        tblProductos.refresh();


    }

    // Alerta
    private void mostrarAlerta(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setContentText(msg);
        a.show();
    }
    

}