package model;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Bomba implements Runnable {
    private int linha, coluna;
    private final long tempoCriaçao;
    private final long tempoExplodir = 5000;
    private final Runnable explodir;
    
    private boolean trap;
    private int camuflagem;
    
    private volatile boolean ativo = true;
    private volatile boolean pausado = false;
    private Thread tBomba;
    
    public Bomba(int linha, int coluna, Runnable explodir ){
        this.linha = linha;
        this.coluna = coluna;
        this.tempoCriaçao = System.currentTimeMillis();
        this.trap = false;
        this.camuflagem = 0;
        this.explodir = explodir;
    }
    
    public void iniciarThread(){
        this.tBomba  = new Thread( this , "Bomba" );
        tBomba.start();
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
    
    public void cancelar() {
        ativo = false;
        if( tBomba != null )
            tBomba.interrupt();
    }

    public void pausar() {
        this.pausado = !this.pausado;
    }
    
    @Override
    public void run(){
        long contador = 0;
        long ultimoCont = System.currentTimeMillis();
        while( ativo == true && contador < tempoExplodir ){
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        
            if( ativo == false )
                return;

            long agora = System.currentTimeMillis();
            if( pausado == false ){
                contador +=  agora - ultimoCont;
            }
            ultimoCont = agora;
        }
        
        if( ativo == true && explodir != null ){
            SwingUtilities.invokeLater( explodir );
        }
    }
}
