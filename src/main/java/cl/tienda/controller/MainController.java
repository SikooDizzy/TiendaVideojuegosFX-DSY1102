package cl.tienda.controller;

import cl.tienda.dao.ProductoDAOImpl;
import cl.tienda.exception.PersistenciaException;
import cl.tienda.model.ProductoDigital;
import cl.tienda.repository.ProductoRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<ProductoDigital> tablaProductos;
    @FXML private TableColumn<ProductoDigital, Integer> colId;
    @FXML private TableColumn<ProductoDigital, String> colTitulo;
    @FXML private TableColumn<ProductoDigital, String> colTipo;
    @FXML private TableColumn<ProductoDigital, String> colGenero;
    @FXML private TableColumn<ProductoDigital, String> colDesarrolladora;
    @FXML private TableColumn<ProductoDigital, Double> colPrecioBase;
    @FXML private TableColumn<ProductoDigital, Double> colPrecioFinal;

    private final ProductoRepository repository;
    private final ObservableList<ProductoDigital> listaProductos = FXCollections.observableArrayList();
    private FilteredList<ProductoDigital> listaFiltrada;

    public MainController() {
        this.repository = new ProductoRepository(new ProductoDAOImpl());
    }

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idProducto"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoProducto()));
        colGenero.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreGenero()));
        colDesarrolladora.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNombreDesarrolladora()));
        colPrecioBase.setCellValueFactory(new PropertyValueFactory<>("precioBase"));
        colPrecioFinal.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().calcularPrecioFinal()).asObject());

        listaFiltrada = new FilteredList<>(listaProductos, p -> true);
        tablaProductos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.toLowerCase().trim();
            listaFiltrada.setPredicate(p -> {
                if (filtro.isEmpty()) return true;
                return p.getTitulo().toLowerCase().contains(filtro)
                        || p.getTipoProducto().toLowerCase().contains(filtro)
                        || p.getNombreGenero().toLowerCase().contains(filtro);
            });
        });

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            listaProductos.setAll(repository.obtenerTodos());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", e.getMessage());
        }
    }

    @FXML
    private void onAgregar() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ProductoDigital seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un producto de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        ProductoDigital seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un producto para eliminar.");
            return;
        }
        try {
            if (repository.eliminarProducto(seleccionado.getIdProducto())) {
                cargarDatos();
                mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Producto eliminado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    private void onVerDetalle() {
        ProductoDigital p = tablaProductos.getSelectionModel().getSelectedItem();
        if (p == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona un producto para ver su clave y detalle.");
            return;
        }
        String info = "Tipo: " + p.getTipoProducto()
                + "\nDetalle entrega: " + p.obtenerDetalleEntrega()
                + "\nPrecio final (con reglas/IVA): $" + p.calcularPrecioFinal()
                + "\nClave de activación generada: " + p.generarClaveActivacion();
        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de " + p.getTitulo(), info);
    }

    private void abrirFormulario(ProductoDigital productoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/tienda/view/ProductoFormView.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle(productoEditar == null ? "Nuevo Producto" : "Editar Producto");
            stage.initModality(Modality.APPLICATION_MODAL);

            ProductoFormController ctrl = loader.getController();
            ctrl.setContexto(repository, productoEditar, this::cargarDatos);

            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
