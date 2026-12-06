package model;
import javax.swing.Timer;

public class Bomba implements Runnable {
    private int linha, coluna;
    private Timer timer;
    private final long tempoCriaçao;
    private boolean trap;
    private int camuflagem;
    
    public Bomba(int linha, int coluna){
        this.linha = linha;
        this.coluna = coluna;
        this.tempoCriaçao = System.currentTimeMillis();
        this.trap = false;
        this.camuflagem = 0;
    }

    public int getLinha() {
        return linha;
    }

    public void setLinha(int linha) {
        this.linha = linha;
    }

    public int getColuna() {
        return coluna;
    }

    public void setColuna(int coluna) {
        this.coluna = coluna;
    }

    public Timer getTimer() {
        return timer;
    }

    public void setTimer(Timer timer) {
        this.timer = timer;
    }

    public boolean isTrap() {
        return trap;
    }

    public void setTrap(boolean trap) {
        this.trap = trap;
    }

    public int getCamuflagem() {
        return camuflagem;
    }

    public void setCamuflagem(int camuflagem) {
        this.camuflagem = camuflagem;
    }   

    public long getTempoCriaçao() {
        return tempoCriaçao;
    }
    
    public void run(){
    
    }
}
