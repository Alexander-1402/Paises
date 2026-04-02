package org.example.paises;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class MainController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtHabitantes;
    @FXML private TextField txtBuscar;
    @FXML private Label lblMensaje;
    @FXML private Label lblPagina;
    @FXML private Label lblTotal;

    @FXML private TableView<Item> tablaItems;
    @FXML private TableColumn<Item, Integer> colPosicion;
    @FXML private TableColumn<Item, String>  colNombre;
    @FXML private TableColumn<Item, Integer> colHabitantes;
    @FXML private TableColumn<Item, Integer> colEquivalencia;

    private final ItemDAO itemDAO = new ItemDAO();
    private List<Item> listaCompleta;
    private int paginaActual = 1;
    private final int ITEMS_POR_PAGINA = 10;

    @FXML
    public void initialize() {
        colPosicion.setCellValueFactory(new PropertyValueFactory<>("posicion"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colHabitantes.setCellValueFactory(new PropertyValueFactory<>("habitantes"));
        colEquivalencia.setCellValueFactory(new PropertyValueFactory<>("equivalencia"));

        // Personalizar columna equivalencia para mostrar "X Vaticanos"
        colEquivalencia.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item == 1 ? "1 Vaticano (BASE)" : item + " Vaticanos");
                }
            }
        });

        // Personalizar columna habitantes con formato de miles
        colHabitantes.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("%,d", item));
                }
            }
        });

        cargarTabla();
    }

    @FXML
    public void registrar() {
        String nombre = txtNombre.getText().trim();
        String habitantesText = txtHabitantes.getText().trim();

        if (nombre.isEmpty() || habitantesText.isEmpty()) {
            mostrarMensaje("⚠️ Completa todos los campos.", "orange");
            return;
        }

        int habitantes;
        try {
            habitantes = Integer.parseInt(habitantesText);
            if (habitantes <= 0) {
                mostrarMensaje("⚠️ El número de habitantes debe ser mayor a cero.", "orange");
                return;
            }
        } catch (NumberFormatException e) {
            mostrarMensaje("⚠️ El número de habitantes debe ser un número entero.", "orange");
            return;
        }

        boolean exito = itemDAO.registrarItem(nombre, habitantes);

        if (exito) {
            int equivalencia = itemDAO.calcularEquivalencia(habitantes);
            mostrarMensaje("✅ " + nombre + " registrado — equivale a " + equivalencia + " Vaticanos.", "green");
            txtNombre.clear();
            txtHabitantes.clear();
            txtNombre.requestFocus();
            cargarTabla();
        } else {
            mostrarMensaje("❌ El país '" + nombre + "' ya está registrado.", "red");
        }
    }

    @FXML
    public void buscar() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            cargarTabla();
            return;
        }
        List<Item> resultados = itemDAO.buscarPorNombre(texto);
        ObservableList<Item> obs = FXCollections.observableArrayList(resultados);
        tablaItems.setItems(obs);
        lblTotal.setText("Resultados: " + resultados.size() + " países");
        lblPagina.setText("Búsqueda activa");
    }

    @FXML
    public void verTodos() {
        txtBuscar.clear();
        paginaActual = 1;
        cargarTabla();
    }

    @FXML
    public void eliminar() {
        Item seleccionado = tablaItems.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("⚠️ Selecciona un país de la tabla para eliminar.", "orange");
            return;
        }

        if (seleccionado.getPosicion() == 1) {
            mostrarMensaje("❌ No se puede eliminar el Vaticano, es la unidad base del sistema.", "red");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar " + seleccionado.getNombre() + "?");
        alerta.setContentText("Esta acción no se puede deshacer.");

        alerta.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                itemDAO.eliminarItem(seleccionado.getId());
                mostrarMensaje("🗑 " + seleccionado.getNombre() + " eliminado correctamente.", "green");
                cargarTabla();
            }
        });
    }

    @FXML
    public void paginaAnterior() {
        if (paginaActual > 1) {
            paginaActual--;
            mostrarPagina();
        }
    }

    @FXML
    public void paginaSiguiente() {
        int totalPaginas = (int) Math.ceil((double) listaCompleta.size() / ITEMS_POR_PAGINA);
        if (paginaActual < totalPaginas) {
            paginaActual++;
            mostrarPagina();
        }
    }

    private void cargarTabla() {
        listaCompleta = itemDAO.obtenerTodos();
        paginaActual = 1;
        mostrarPagina();
    }

    private void mostrarPagina() {
        int total = listaCompleta.size();
        int totalPaginas = (int) Math.ceil((double) total / ITEMS_POR_PAGINA);
        if (totalPaginas == 0) totalPaginas = 1;

        int desde = (paginaActual - 1) * ITEMS_POR_PAGINA;
        int hasta = Math.min(desde + ITEMS_POR_PAGINA, total);

        List<Item> subLista = listaCompleta.subList(desde, hasta);
        ObservableList<Item> obs = FXCollections.observableArrayList(subLista);
        tablaItems.setItems(obs);

        lblPagina.setText("Página " + paginaActual + " de " + totalPaginas);
        lblTotal.setText("Total: " + total + " países registrados");
    }

    private void mostrarMensaje(String mensaje, String color) {
        lblMensaje.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13;");
        lblMensaje.setText(mensaje);
    }
}