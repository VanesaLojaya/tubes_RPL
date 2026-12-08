package demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "Todo")
public class Todo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // Id_Todo is IDENTITY(1,1)
    @Column(name = "Id_Todo")
    private Integer idTodo;

    @Column(name = "Isi_Task")
    private String isi;

    @Column(name = "Is_Selesai")
    private boolean selesai;

    public Integer getIdTodo() { return idTodo; }
    public String getIsi() { return isi; }
    public void setIsi(String isi) { this.isi = isi; }
    public boolean isSelesai() { return selesai; }
    public void setSelesai(boolean selesai) { this.selesai = selesai; }
}
