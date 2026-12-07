package model;

import java.util.Random;
import interfacegrafica.JanelaJogo;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Rastreador extends Personagem implements Inimigo, Runnable {
    private int x;
    private int y;
    private Random gerador = new Random();
    private JanelaJogo janela;
    private Thread tMovimento;
    private volatile boolean ativo = true;
    private volatile boolean pausado = false;
    private final int tempoMovimento = 1000;
    private boolean perseguindo;
    
    public Rastreador ( int x, int y, JanelaJogo aThis) {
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
        perseguindo = false;
        int tentativas = 0;
        
        while(!moveu && tentativas < 50){
            tentativas++;
            boolean qualC = gerador.nextBoolean();
            int direcaoX = 0;
            int direcaoY = 0;
            
            // cordenada  do inimigo e do personagem
            int inimigoX = this.x;
            int inimigoY = this.y;
            int personagemY = janela.getJogadorLinha();
            int personagemX = janela.getJogadorColuna();
            
            // distancia de inimigo para jogador 
            int distanciaY = Math.abs( inimigoY - personagemY );
            int distanciaX = Math.abs( inimigoX - personagemX );
            
            if ( inimigoX == personagemX && distanciaY <= 5 && distanciaY > 0 && visaoY( inimigoX, inimigoY, personagemY ) == true ){
    
                perseguindo = true;
                
                
                if ( inimigoY < personagemY ){
                    direcaoY = 1;
                }
                
                else if ( inimigoY > personagemY ){
                    direcaoY = -1;
                }
            }
            
                if ( inimigoY == personagemY && distanciaX <= 5 && distanciaX > 0 && visaoX( inimigoY, inimigoX, personagemX ) == true ){
                    
                    perseguindo = true;

                  if ( inimigoX < personagemX ){
                    direcaoX = 1;
                    }
                
                  else if ( inimigoX > personagemX ){
                    direcaoX = -1;
                    }
                    
                }
                if ( perseguindo == false ){
            if (qualC == true) { 
                // caso queira que fique parado: direcaoX = gerador.nextInt(3) - 1;
                direcaoX = gerador.nextBoolean() ? 1 : -1; //desative essa caso
            }else{
                // caso queira que fique parado: direcaoY = gerador.nextInt(3) - 1;
                direcaoY = gerador.nextBoolean() ? 1 : -1; //desative essa caso
            }
                }
            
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
                if( perseguindo == true )
                    Thread.sleep( tempoMovimento - 200 );
                else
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
    
    private boolean visaoY(int col, int linhaInicial, int linhaFinal) {
        int passo = (linhaFinal > linhaInicial) ? 1 : -1;
        for (int l = linhaInicial + passo; l != linhaFinal; l += passo) {
            if (!janela.podeAndar(l, col)) {
                return false;
            }
        }
        return true;
    }

    private boolean visaoX(int lin, int colInicial, int colFinal) {
        int passo = (colFinal > colInicial) ? 1 : -1;
        for (int c = colInicial + passo; c != colFinal; c += passo) {
            if (!janela.podeAndar(lin, c)) {
                return false;
            }
        }
        return true;
    }
    
    public void pausar(){
        this.pausado = !this.pausado;
    }
}
