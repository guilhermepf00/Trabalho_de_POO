package model;

import java.util.Random;
import interfacegrafica.JanelaJogo;
import javax.swing.Timer;

public class Sabotador extends Personagem implements Inimigo {
    private int x;
    private int y;
    private int velocidade = 1;
    private int larguraMapa = 19;
    private int alturaMapa = 19;
    private Random gerador = new Random();
    private Timer timerMovimento;
    
    private JanelaJogo janela;
    
    public Sabotador ( int x, int y, JanelaJogo aThis) {
        super ( 1 );
        this.x = x;
        this.y = y;
        this.janela = aThis;
        timerMovimento = new Timer(1000, e -> {
            movimento();
            janela.repaint();
        });
        timerMovimento.start();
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
            
            int perseguindoBomba = 0;
            int inimigoX = this.x;
            int inimigoY = this.y;
            
            int BombaY = janela.getBombaLinha();
            int BombaX = janela.getBombaColuna();
            
            int distanciaY = Math.abs( inimigoY - BombaY );
            int distanciaX = Math.abs( inimigoX - BombaX );
            int distanciaTotal = distanciaX + distanciaY;
            
            if ( BombaY >= 0 && BombaX >= 0 && distanciaTotal >= 1 && distanciaTotal <= 8 ){
                perseguindoBomba = 1;
                
                if ( distanciaX >= distanciaY && distanciaX > 0 ){
                    direcaoX = ( inimigoX < BombaX ) ? 1 : -1;
                } else if ( distanciaY > 0 ){
                    direcaoY = ( inimigoY < BombaY ) ? 1 : -1;
                }
            }
            
            if ( perseguindoBomba == 0){
                if (qualC == true) { 
                    direcaoX = gerador.nextBoolean() ? 1 : -1;
                } else {
                    direcaoY = gerador.nextBoolean() ? 1 : -1;
                }
            }
            
            novaColuna = x + (velocidade * direcaoX);
            novaLinha = y + (velocidade * direcaoY);
            
            if (janela.podeAndar(novaLinha, novaColuna)){
                this.x = novaColuna;
                this.y = novaLinha;
                moveu = true;
                janela.pararExplosao(this.y, this.x);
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
        timerMovimento.stop();
    }
    
    public void retomarMovimento() {
        if (timerMovimento != null && getVida() > 0) {
            timerMovimento.start();
        }
    }
}