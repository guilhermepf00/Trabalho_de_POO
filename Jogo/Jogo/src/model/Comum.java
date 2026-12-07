package model;

import java.util.Random;
import interfacegrafica.JanelaJogo;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Comum extends Personagem implements Inimigo, Runnable {
    private int x;
    private int y;
    private int larguraMapa = 19;
    private int alturaMapa = 19;
    private Random gerador = new Random();
    private JanelaJogo janela;
    private Thread tMovimento;
    private volatile boolean ativo = true;
    private volatile boolean pausado = false;
    private final int tempoMovimento = 1000;
    
    public Comum ( int x, int y, JanelaJogo aThis) {
        super ( 1 );
        this.x = x;
        this.y = y;
        this.janela = aThis;
        iniciarThread();
    }
     // movimentaçao aleatoria do inimigo comum 
    
    public void iniciarThread(){
        this.tMovimento  = new Thread( this , "Comum" );
        tMovimento.start();
    }
    
    @Override
    public void movimento(){
        boolean moveu = false;
        int novaColuna = 0;
        int novaLinha = 0;
        
        int tentativas = 0;
        
        while(!moveu && tentativas < 50){
            tentativas++;
            boolean qualC = gerador.nextBoolean();
            int direcaoX = 0;
            int direcaoY = 0;
            if (qualC == true) { 
                // caso queira que fique parado: direcaoX = gerador.nextInt(3) - 1;
                direcaoX = gerador.nextBoolean() ? 1 : -1; //desative essa caso
            }else{
                // caso queira que fique parado: direcaoY = gerador.nextInt(3) - 1;
                direcaoY = gerador.nextBoolean() ? 1 : -1; //desative essa caso
            }
            
            //caso ficar parado seja uma opção
            /*if (direcaoX == 0 && direcaoY == 0){
                break;
            }*/
            
            novaColuna = x + direcaoX;
            novaLinha = y + direcaoY;
            
            if (janela.podeAndar(novaLinha, novaColuna)){
                this.x = novaColuna;
                this.y = novaLinha;
                moveu = true;
            }
        }
    }
    @Override
    public int getX (){
        return x;
    }
    
    @Override
    public int getY(){
        return y;
    }
    
    //timer de movimento
    @Override
    public void pararMovimento(){
        ativo = false;
        pausado = true;
        tMovimento.interrupt();
    }
    
    @Override
    public void retomarMovimento() {
        pausado = false;
    }
    
    @Override
    public void run(){
        
        while( ativo == true && getVida() > 0 ){
            try{
                Thread.sleep( tempoMovimento );
            }catch( InterruptedException e ){
                Thread.currentThread().interrupt();
                break;
            }
            
            if( ativo == false || getVida() <= 0 )
                break;
            SwingUtilities.invokeLater(() -> {
                if ( ativo == true && pausado == false && getVida() > 0) {
                    movimento();
                    janela.repaint();
                }
            });
        }
    }
    
    public void pausar(){
        this.pausado = !this.pausado;
    }
}

