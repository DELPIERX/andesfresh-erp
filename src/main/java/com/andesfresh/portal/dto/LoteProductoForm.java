package com.andesfresh.portal.dto;

import com.andesfresh.portal.modelo.Producto;
import java.util.ArrayList;
import java.util.List;

/** Envoltorio para la carga masiva: Spring no enlaza una List directa en el controlador. */
public class LoteProductoForm {

    private List<Producto> productos = new ArrayList<>();

    public List<Producto> getProductos() { return productos; }
    public void setProductos(List<Producto> productos) { this.productos = productos; }
}
