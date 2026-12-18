package cl.tienda.controller;

import cl.tienda.exception.PersistenciaException;
import cl.tienda.exception.ValidacionException;
import cl.tienda.model.*;
import cl.tienda.repository.ProductoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class ProductoFormController {

    @FXML private TextField txtTitulo;
    @FXML private TextField txtPrecio;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<Genero> cbGenero;
    @FXML private ComboBox<Desarrolladora> cbDesarrolladora;
    @FXML private Label lblExtra1;
    @FXML private TextField txtExtra1;
    @FXML private Label lblExtra2;
    @FXML private TextField txtExtra2;

    private ProductoRepository repository;
    private ProductoDigital productoEditar;
    private Runnable onGuardarCallback;

    @FXML
    public void initialize() {
        cbTipo.getItems().addAll("JUEGO", "DLC", "SUSCRIPCION");
        cbTipo.setValue("JUEGO");
        cbTipo.setOnAction(e -> actualizarCamposPorTipo());
        dpFecha.setValue(LocalDate.now());
        actualizarCamposPorTipo();
    }

    public void setContexto(ProductoRepository repository, ProductoDigital productoEditar, Runnable onGuardarCallback) {
        this.repository = repository;
        this.productoEditar = productoEditar;
        this.onGuardarCallback = onGuardarCallback;

        try {
            cbGenero.getItems().setAll(repository.obtenerGeneros());
            cbDesarrolladora.getItems().setAll(repository.obtenerDesarrolladoras());
            if (!cbGenero.getItems().isEmpty()) cbGenero.setValue(cbGenero.getItems().get(0));
            if (!cbDesarrolladora.getItems().isEmpty()) cbDesarrolladora.setValue(cbDesarrolladora.getItems().get(0));
        } catch (PersistenciaException e) {
            mostrarAlerta("Error al cargar catálogos: " + e.getMessage());
        }

        if (productoEditar != null) {
            txtTitulo.setText(productoEditar.getTitulo());
            txtPrecio.setText(String.valueOf(productoEditar.getPrecioBase()));
            dpFecha.setValue(productoEditar.getFechaLanzamiento());
            cbTipo.setValue(productoEditar.getTipoProducto());
            actualizarCamposPorTipo();

            if (productoEditar instanceof VideojuegoBase v) {
                txtExtra1.setText(String.valueOf(v.getTamanoGB()));
                txtExtra2.setText(v.getPlataformas());
            } else if (productoEditar instanceof DLC d) {
                txtExtra1.setText(d.getTipoContenido());
            } else if (productoEditar instanceof Suscripcion s) {
                txtExtra1.setText(String.valueOf(s.getDuracionMeses()));
            }
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        if ("JUEGO".equals(tipo)) {
            lblExtra1.setText("Tamaño (GB):");
            lblExtra2.setText("Plataformas:");
            lblExtra2.setVisible(true);
            txtExtra2.setVisible(true);
        } else if ("DLC".equals(tipo)) {
            lblExtra1.setText("Tipo contenido:");
            lblExtra2.setVisible(false);
            txtExtra2.setVisible(false);
        } else {
            lblExtra1.setText("Duración (meses):");
            lblExtra2.setVisible(false);
            txtExtra2.setVisible(false);
        }
    }

    @FXML
    private void onGuardar() {
        try {
            ProductoDigital producto = construirProductoValidado();
            if (productoEditar == null) {
                repository.agregarProducto(producto);
            } else {
                producto.setIdProducto(productoEditar.getIdProducto());
                repository.actualizarProducto(producto);
            }
            if (onGuardarCallback != null) onGuardarCallback.run();
            cerrarVentana();
        } catch (ValidacionException | NumberFormatException e) {
            mostrarAlerta(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta("Error de base de datos: " + e.getMessage());
        }
    }

    private ProductoDigital construirProductoValidado() throws ValidacionException {
        String titulo = txtTitulo.getText().trim();
        if (titulo.isEmpty()) throw new ValidacionException("El título no puede estar vacío.");

        double precio;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("El precio debe ser un número válido.");
        }
        if (precio < 0) throw new ValidacionException("El precio no puede ser negativo.");

        LocalDate fecha = dpFecha.getValue();
        if (fecha == null) throw new ValidacionException("Debes seleccionar una fecha de lanzamiento.");

        Genero genero = cbGenero.getValue();
        Desarrolladora dev = cbDesarrolladora.getValue();
        if (genero == null || dev == null) throw new ValidacionException("Selecciona género y desarrolladora.");

        String tipo = cbTipo.getValue();
        return switch (tipo) {
            case "DLC" -> {
                String cont = txtExtra1.getText().trim();
                if (cont.isEmpty()) throw new ValidacionException("Indica el tipo de contenido del DLC.");
                yield new DLC(0, titulo, precio, fecha, genero, dev, cont);
            }
            case "SUSCRIPCION" -> {
                int meses;
                try {
                    meses = Integer.parseInt(txtExtra1.getText().trim());
                } catch (NumberFormatException e) {
                    throw new ValidacionException("Los meses de suscripción deben ser un número entero.");
                }
                if (meses <= 0) throw new ValidacionException("La duración debe ser mayor a 0 meses.");
                yield new Suscripcion(0, titulo, precio, fecha, genero, dev, meses);
            }
            default -> {
                double gb;
                try {
                    gb = Double.parseDouble(txtExtra1.getText().trim());
                } catch (NumberFormatException e) {
                    throw new ValidacionException("El tamaño en GB debe ser numérico.");
                }
                String plat = txtExtra2.getText().trim();
                if (plat.isEmpty()) throw new ValidacionException("Indica las plataformas disponibles.");
                yield new VideojuegoBase(0, titulo, precio, fecha, genero, dev, gb, plat);
            }
        };
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtTitulo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Validación");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
