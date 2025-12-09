package com.liverpool.fourpl.util;

import java.util.List;
import java.util.Objects;

/**
 * Contiene todos los modelos del menú en un solo archivo.
 */
public final class MenuModels {

    private MenuModels() {} // Evita instanciación

    // ===== Modelo principal =====
    public static class MenuItem {
        private String titulo;
        private String url;
        private boolean submenu;
        private List<SubmenuItem> submenuCont;

        public MenuItem() {}

        public MenuItem(String titulo, String url, boolean submenu, List<SubmenuItem> submenuCont) {
            this.titulo = titulo;
            this.url = url;
            this.submenu = submenu;
            this.submenuCont = submenuCont;
        }
        
        public MenuItem(String titulo, String url) {
            this.titulo = titulo;
            this.url = url;
            this.submenu = false;
        }

        public String getTitulo() { return titulo; }
        public void setTitulo(String titulo) { this.titulo = titulo; }

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }

        public boolean isSubmenu() { return submenu; }
        public void setSubmenu(boolean submenu) { this.submenu = submenu; }

        public List<SubmenuItem> getSubmenuCont() { return submenuCont; }
        public void setSubmenuCont(List<SubmenuItem> submenuCont) { this.submenu = true; this.submenuCont = submenuCont; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MenuItem)) return false;
            MenuItem that = (MenuItem) o;
            return submenu == that.submenu &&
                   Objects.equals(titulo, that.titulo) &&
                   Objects.equals(url, that.url) &&
                   Objects.equals(submenuCont, that.submenuCont);
        }

        @Override public int hashCode() {
            return Objects.hash(titulo, url, submenu, submenuCont);
        }

        @Override public String toString() {
            return "MenuItem{" +
                   "titulo='" + titulo + '\'' +
                   ", url='" + url + '\'' +
                   ", submenu=" + submenu +
                   ", submenuCont=" + submenuCont +
                   '}';
        }
    }

    // ===== Modelo del submenú =====
    public static class SubmenuItem {
        private String titulo;
        private String url;

        public SubmenuItem() {}

        public SubmenuItem(String titulo, String url) {
            this.titulo = titulo;
            this.url = url;
        }

        public String getTitulo() { return titulo; }
        public void setTitulo(String titulo) { this.titulo = titulo; }

        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }

        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SubmenuItem)) return false;
            SubmenuItem that = (SubmenuItem) o;
            return Objects.equals(titulo, that.titulo) &&
                   Objects.equals(url, that.url);
        }

        @Override public int hashCode() {
            return Objects.hash(titulo, url);
        }

        @Override public String toString() {
            return "SubmenuItem{" +
                   "titulo='" + titulo + '\'' +
                   ", url='" + url + '\'' +
                   '}';
        }
    }
}