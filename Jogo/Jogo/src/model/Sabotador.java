package model;

import java.util.Random;
import interfacegrafica.JanelaJogo;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Sabotador extends Personagem implements Inimigo, Runnable {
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
    
    public Sabotador ( int x, int y, JanelaJogo aThis) {
        super ( 1 );
        this.x = x;
        this.y = y;
        this.janela = aThis;
        iniciarThread();
    }
    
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
            boolean qualC;
            int direcaoX = 0;
            int direcaoY = 0;
            
            int inimigoX = this.x;
            int inimigoY = this.y;
            
            int BombaY = janela.getBombaLinha();
            int BombaX = janela.getBombaColuna();
            
            int distanciaY = Math.abs( inimigoY - BombaY );
            int distanciaX = Math.abs( inimigoX - BombaX );
            int distanciaTotal = distanciaX + distanciaY;
            
            boolean perseguindoBomba = ( BombaY >= 0 && BombaX >= 0 && distanciaTotal >= 1 && distanciaTotal <= 8 );

            if (perseguindoBomba) {
                boolean tentarXPrimeiro = ( tentativas % 2 == 1 ) ? ( distanciaX >= distanciaY ) : ( distanciaY >= distanciaX );

                if ( tentarXPrimeiro && distanciaX > 0 ) {
                    direcaoX = ( inimigoX < BombaX ) ? 1 : -1;
                } else if ( distanciaY > 0 ) {
                    direcaoY = ( inimigoY < BombaY ) ? 1 : -1;
                } else if ( distanciaX > 0 ) {
                    direcaoX = ( inimigoX < BombaX ) ? 1 : -1;
                }
            } else {
                qualC = gerador.nextBoolean();
                if ( qualC ) {
                    direcaoX = gerador.nextBoolean() ? 1 : -1;
                } else {
                    direcaoY = gerador.nextBoolean() ? 1 : -1;
                }
            }
            
            novaColuna = this.x + direcaoX;
            novaLinha = this.y + direcaoY;
            
            if (janela.podeAndar(novaLinha, novaColuna)){
                this.x = novaColuna;
                this.y = novaLinha;
                moveu = true;
                janela.sabotarBomba(this.y + 1, this.x);
                janela.sabotarBomba(this.y - 1, this.x);
                janela.sabotarBomba(this.y, this.x + 1);
                janela.sabotarBomba(this.y, this.x - 1);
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