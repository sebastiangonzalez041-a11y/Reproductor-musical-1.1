package entidades;

public class Cancion {
    private String titulo;
    private String duracion;
    private int año;
    private String genero;

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDuracion() { return duracion; }
    public void setDuracion(String duracion) { this.duracion = duracion; }

    public int getAño() { return año; }
    public void setAño(int año) { this.año = año; }

    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
}
