package interfacegrafica;

import static interfacegrafica.Sprites.carregarSprites;
import static interfacegrafica.Sprites.spritePlayer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.*;
import model.Comum;
import model.Rastreador;
import model.Sabotador;
import model.Principal;
import model.Bomba;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;
import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import jogo.SessaoJogo;
import model.Caixas;
import model.Inimigo;
import model.Personagem;

public class JanelaJogo extends JPanel{
    private static final int LINHAS = 21;
    private static final int COLUNAS = 21;
    private static final int CELULA = 50;
    private final int[][] mapa = new int[LINHAS][COLUNAS];
    private int jogadorLinha = 1;
    private int jogadorColuna = 1;
    private int bombaLinha = -1;
    private int bombaColuna = -1;
    private boolean pausado = false;
    private JButton Btpause;
    private Runnable acaoSair;
    private Principal jogador = SessaoJogo.getInstance().getJogadorAtual();
    
    private Comum inimigoC;
    private Rastreador inimigoR;
    private Sabotador inimigoS;
    
    Map <String, Bomba> bomba = new LinkedHashMap<>();
    private final Map <String, Timer> timersBomba = new LinkedHashMap<>();
    
    ArrayList <Inimigo> inimigosArray = new ArrayList<>();
    
    Map <String, Caixas> caixasMap = new LinkedHashMap<>();
    Map <String, Caixas> PowerUps = new LinkedHashMap<>();

    public void setAcaoSair(Runnable acaoSair) {
        this.acaoSair = acaoSair;
    }

    public boolean isPausado() {
        return pausado;
    }

    public void pausar() {
        pausado = !pausado;
        if (Btpause != null) {
            Btpause.setText(pausado ? "Continuar" : "Pause");
        }
        if (pausado) {
            if (inimigoC != null) inimigoC.pararMovimento();
            if (inimigoR != null) inimigoR.pararMovimento();
            if (inimigoS != null) inimigoS.pararMovimento();
        } else {
            if (inimigoC != null) inimigoC.retomarMovimento();
            if (inimigoR != null) inimigoR.retomarMovimento();
            if (inimigoS != null) inimigoS.retomarMovimento();
        }

        for (Timer t : timersBomba.values()) {
            if (pausado) {
                t.stop();
            } else {
                t.start();
            }
        }

        repaint();

        if (pausado) {
            abrirMenuPause();
        }
    }

    private void abrirMenuPause() {
        java.awt.Window pai = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(pai, "Pause", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setSize(300, 150);
        dialogo.setLocationRelativeTo(this);
        dialogo.setResizable(false);

        JPanel painel = new JPanel(new java.awt.BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel mensagem = new JLabel("Jogo pausado", SwingConstants.CENTER);
        mensagem.setFont(new Font("Arial", Font.BOLD, 16));
        painel.add(mensagem, java.awt.BorderLayout.NORTH);

        JPanel botoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 15, 10));
        JButton btContinuar = new JButton("Continuar");
        JButton btSair = new JButton("Sair e Salvar");

        btContinuar.addActionListener(e -> {
            dialogo.dispose();
            if (pausado) {
                pausar();
            }
        });

        btSair.addActionListener(e -> {
            dialogo.dispose();
            if (pai != null) {
                pai.dispose();
            }
            System.exit(0);
        });

        botoes.add(btContinuar);
        botoes.add(btSair);
        painel.add(botoes, java.awt.BorderLayout.CENTER);

        dialogo.setContentPane(painel);
        dialogo.setVisible(true);
    }

    
    
    public int getJogadorLinha(){
        return jogadorLinha;
    }
    
    public int getJogadorColuna(){
        return jogadorColuna;
    }
    
    public int getBombaLinha(){
        return bombaLinha;
    }
    
    public int getBombaColuna(){
        return bombaColuna;
    }
    
    public JanelaJogo( ) {
        inimigoC = new Comum(1, 19, this);
        inimigoR = new Rastreador(19, 1, this);
        inimigoS = new Sabotador(19, 19, this);
        
        inimigosArray.add(0, inimigoC);
        inimigosArray.add(1, inimigoR);
        inimigosArray.add(2, inimigoS);
        
        int caixas = 30;
        
        gerarMapa(jogador.getMapa(), caixas);
        
        vincular("UP", -1, 0);
        vincular("DOWN", 1, 0);
        vincular("LEFT", 0, -1);
        vincular("RIGHT", 0, 1);
        vincular("SPACE", 0, 0);
    }
    
    public void gerarMapa(String caminho, int caixas){
        if( caminho == null ){
            throw new IllegalArgumentException( "O mapa não foi encontrado: " + jogador.getMapa() );
        }
        int linha = 0, coluna = 0;
        File arquivo = new File( "src/" + caminho );
        try( Scanner scanner = new Scanner(arquivo) ){
            while(scanner.hasNext() && linha < LINHAS ){
                String atual = scanner.next();
                switch( atual ){
                    case "0" -> mapa[linha][coluna] = 0;
                    case "1" -> mapa[linha][coluna] = 1;
                    case "2" -> mapa[linha][coluna] = 2;
                    case "3" -> { 
                        mapa[linha][coluna] = 3; 
                        jogadorLinha = linha;
                        jogadorColuna = coluna;
                    }
                    default -> throw new IllegalArgumentException( "Houve um problema na leitura do mapa" );
                }
                coluna++;
                if( coluna == COLUNAS ){
                    coluna = 0;
                    linha++;
                }
            }
        }catch( FileNotFoundException erro ){
            System.out.println("Arquivo não encontrado! Caminho recebido: " + caminho);
        }
        //GERAR CAIXAS
        Random r = new Random();
        while( caixas != 0 ){
            int rlinha = r.nextInt(19) + 1, rcoluna = r.nextInt(19) + 1;
            if( mapa[rlinha][rcoluna] == 0 ){
                boolean emCima = false;
                for( Inimigo i: inimigosArray ){
                    if( rcoluna == i.getX() && rlinha == i.getY() ){
                        emCima = true;
                        break;
                    }
                }
                boolean pertoJogador = 
                        ( rlinha == jogadorLinha && rcoluna == jogadorColuna ) ||
                        ( rlinha == jogadorLinha + 1 && rcoluna == jogadorColuna ) ||
                        ( rlinha == jogadorLinha && rcoluna == jogadorColuna + 1 ) || 
                        ( rlinha == jogadorLinha - 1 && rcoluna == jogadorColuna ) || 
                        ( rlinha == jogadorLinha && rcoluna == jogadorColuna - 1 );
                
                if( emCima == false && pertoJogador == false ){
                    mapa[rlinha][rcoluna] = 2;
                    Caixas novaCaixa = new Caixas( jogador );
                    if( caixas == 1 )
                        novaCaixa.setPowerUp("SAIDA");
                    String senha = rlinha + "|" + rcoluna;
                    caixasMap.put(senha, novaCaixa);
                    caixas--;
                    
                }
            }
        }
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g.create();
        
        double Zoom = 1.25;
        
        int larguraPainel = getWidth(), alturaPainel = getHeight();
        int playerPixelX = jogadorColuna * CELULA, playerPixelY = jogadorLinha * CELULA;
        
        int offsetX = (int) ((larguraPainel / 2) - (playerPixelX + CELULA / 2) * Zoom);
        int offsetY = (int) ((alturaPainel / 2) - (playerPixelY + CELULA / 2) * Zoom);
        
        g2d.translate(offsetX, offsetY);
        g2d.scale(Zoom, Zoom);
        
        carregarSprites();
        for (int i = 0; i < LINHAS; i++){
            for (int c = 0; c < COLUNAS; c++){
                int x = c * CELULA;
                int y = i * CELULA;
                
                g2d.setColor(mapa[i][c] == 1 ? Color.DARK_GRAY : 
                        (mapa[i][c] == 2 ? Color.ORANGE : 
                        (mapa[i][c] == 5 ? Color.RED : 
                        new Color(210, 235, 210))));
                
                g2d.fillRect(x,y, CELULA, CELULA);
                g2d.setColor(Color.GRAY);
                g2d.drawRect(x, y, CELULA, CELULA);
                    
                Image sprColetavel;
                switch ( mapa[i][c] ) {
                    case 10 -> sprColetavel = Sprites.spriteVida;
                    case 11 -> sprColetavel = Sprites.spriteRaio;
                    case 12 -> sprColetavel = Sprites.spriteBS;
                    case 100 -> sprColetavel = Sprites.spriteSaida;
                    default -> sprColetavel = null;
                }
                if ( sprColetavel != null ) {
                    g2d.drawImage(sprColetavel, x, y, CELULA, CELULA, this);
                }
            }
        }
        g2d.drawImage(Sprites.spritePlayer, jogadorColuna * CELULA + 3, jogadorLinha * CELULA - 20, CELULA , CELULA + 15, this);
        
        for( Inimigo i : inimigosArray ){
            // inimigo Comum
            if( i instanceof Comum )
            g2d.drawImage(Sprites.spriteComum, i.getX() * CELULA + 3, i.getY() * CELULA - 20, CELULA , CELULA + 15, this);
            else
                // inimigo Rastreador
                if( i instanceof Rastreador )
                g2d.drawImage(Sprites.spriteRastreador, i.getX() * CELULA + 3, i.getY() * CELULA - 20, CELULA , CELULA + 15, this);
                else
                    // inimigo Sabotador
                    if( i instanceof Sabotador )
                    g2d.drawImage(Sprites.spriteSabotador, i.getX() * CELULA + 3, i.getY() * CELULA - 20, CELULA , CELULA + 15, this);
        }
        // Bomba
        g2d.setColor(Color.YELLOW);
        for( Bomba b : bomba.values() )
            g2d.fillOval(b.getColuna() * CELULA + 3, b.getLinha() * CELULA + 3, CELULA - 6, CELULA - 6);
        
        
    }
    
    private void mover(int di, int dc) {
        if (pausado) {
            return;
        }
        int novaLinha = jogadorLinha + di;
        int novaColuna = jogadorColuna + dc;
        if (novaLinha < 0 || novaLinha >= LINHAS || novaColuna < 0 || novaColuna >= COLUNAS) {
            return;
        }
        if (mapa[novaLinha][novaColuna] == 1 || mapa[novaLinha][novaColuna] == 2) {
            return;
        }
        jogadorLinha = novaLinha;
        jogadorColuna = novaColuna;
        
        //Verifica se tem um powerUp no chão
        String chave = jogadorLinha + "|" + jogadorColuna;
        Caixas drop = PowerUps.remove(chave);
        if( drop != null ){
            drop.upgrade();
            mapa[jogadorLinha][jogadorColuna] = 0;
        }
        repaint();
        
        //Verifica dano do inimigo no per
        for( Inimigo i : inimigosArray ){
            if( jogadorLinha == i.getY() && jogadorColuna == i.getX()){
                tratarDano();
            }
        }
 }

    private void vincular(String tecla, int di, int dc) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla), tecla);
        getActionMap().put(tecla, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (tecla.equals("SPACE")){
                    plantarBomba();
                } else {
                    mover(di, dc);
                }
            }
        });
    }

    public void pararExplosao(int linha, int coluna) {
        String senha = linha + "/" + coluna;
        Timer t = timersBomba.get(senha);
        System.out.println("PASSOU -> senha=" + senha + " | t=" + t + " | mapaTimers=" + timersBomba.keySet());
        if (t != null) {
            t.stop();
            timersBomba.remove(senha);
            if (bombaLinha == linha && bombaColuna == coluna) {
                bombaLinha = -1;
                bombaColuna = -1;
            }
            repaint();
        }
        Principal principal = new Principal();
        int quantidade = principal.getQuantidadeBombasSimultâneas();
      principal.setQuantidadeBombasSimultâneas( quantidade + 1);
    }
    
    public void plantarBomba(){
        if (pausado) {
            return;
        }
        String senha = jogadorLinha + "/" + jogadorColuna;
        
        if (bomba.containsKey(senha)) {
            return;
        }
        
        if( bomba.size() >= jogador.getQuantidadeBombasSimultâneas() ){
            return;
        }
        
        Bomba novaBomba = new Bomba( jogadorLinha, jogadorColuna);
        bombaLinha = jogadorLinha;
        bombaColuna = jogadorColuna;
        bomba.put(senha,novaBomba);
        repaint();
        System.out.println("PLANTOU -> senha=" + senha + " | timersBomba=" + timersBomba.keySet());
        
        //pega a distancia do inimigo em relação a bomba 
        int distanciaBombaY = Math.abs( inimigoS.getY() - novaBomba.getLinha() );
        int distanciaBombaX = Math.abs( inimigoS.getX() - novaBomba.getColuna() );
         
        //desarma a bomba 
        if ( distanciaBombaY >= 2 || distanciaBombaX >= 2 ){

        Timer explosão = new Timer(5000, e ->{
            timersBomba.remove(senha);
            int l = novaBomba.getLinha(), c =  novaBomba.getColuna();  
            
            mapa[l][c] = 5;

            int esquerda = novaBomba.getColuna() - jogador.getRaioDeExplosão();
            for ( int j = c - 1 ; j >= esquerda; j-- ){
                if( mapa[l][j] == 2 ){
                    mapa[l][j] = 5;
                    droparPowerUp( l , j );
                    break;
                }
                if ( mapa[l][j] == 1 )
                    break;
                else {
                        mapa[l][j] = 5;
                }
            }

            int direita = novaBomba.getColuna() + jogador.getRaioDeExplosão();
            for ( int j = c + 1 ; j <= direita; j++ ){
                if( mapa[l][j] == 2 ){
                    mapa[l][j] = 5;
                    droparPowerUp( l , j );
                    break;
                }
                if ( mapa[l][j] == 1 )
                    break;
                else {
                        mapa[l][j] = 5;
                }
            }

            int cima = novaBomba.getLinha() - jogador.getRaioDeExplosão();
            for ( int i = l - 1 ; i >= cima; i-- ){
                if( mapa[i][c] == 2 ){
                    mapa[i][c] = 5;
                    droparPowerUp( i , c );
                    break;
                }
                if ( mapa[i][c] == 1 )
                    break;
                else {
                        mapa[i][c] = 5;
                }
            }

            int baixo = novaBomba.getLinha() + jogador.getRaioDeExplosão();
            for ( int i = l + 1 ; i <= baixo; i++ ){
                if( mapa[i][c] == 2 ){
                    mapa[i][c] = 5;
                    droparPowerUp( i , c );
                    break;
                }
                if ( mapa[i][c] == 1 )
                    break;
                else {
                        mapa[i][c] = 5;
                }
            }
            
            
            //Sistema de dano inimigos
            for( int i = inimigosArray.size() - 1; i >= 0; i-- ){
                Inimigo inimigo = inimigosArray.get(i);
                
                if( mapa[inimigo.getY()][inimigo.getX()] == 5){
                    Personagem p = (Personagem) inimigo;
                    p.setVida( p.getVida() - 1 );
                    if( p.getVida() == 0){
                        inimigo.pararMovimento();
                        inimigosArray.remove(i);
                    }
                }
                    
            }
            
            //Dano no personagem
            if( mapa[jogadorLinha][jogadorColuna] == 5){
                tratarDano();
            }
            
            bomba.remove(senha);
            
            // reinicia depois que a bomba explode
            if (bombaLinha == l && bombaColuna == c) {
                bombaLinha = -1;
                bombaColuna = -1;
            }
            repaint(); // Atualiza a tela imediatamente após limpar os blocos ao redor
            
            Timer fogoTimer = new Timer(1500, f ->{
                for (int i = 0; i < LINHAS; i++){
                    for (int j = 0; j < COLUNAS; j++){
                        if (mapa[i][j] == 5){
                            String s = i + "|" + j;
                            if( PowerUps.containsKey(s) ){
                                mapa[i][j] = switch ( PowerUps.get(s).getPowerUp() ){
                                    case "VIDA" -> 10;
                                    case "RAIO" -> 11;
                                    case "BS" -> 12;
                                    case "SAIDA" -> 100;
                                    default -> 0;
                                };
                            }else{
                                mapa[i][j] = 0;
                            }
                        } 
                    }
                }
                repaint();
            });
            fogoTimer.setRepeats(false);
            fogoTimer.start();
        
        });
        
        explosão.setRepeats(false);
        timersBomba.put(senha, explosão);
        explosão.start();
    }
    }
    
    public void droparPowerUp(int x, int y){
        String chave = x +  "|" + y;
        Caixas powerUp = caixasMap.remove( chave );
        if( powerUp.getPowerUp() != null ){
            PowerUps.put( chave, powerUp );
        }//Continuar daqui
            
    }
    
    public boolean podeAndar(int linha, int coluna) {
        if (linha < 0 || linha >= LINHAS || coluna < 0 || coluna >= COLUNAS){
            return false;
        }
        return mapa[linha][coluna] != 1 && mapa[linha][coluna] != 2;
    }
    
    public void tratarDano(){
        if (pausado) {
            return;
        }
        jogador.tomarDano();
        if( jogador.getVida() <= 0){
            System.out.println("Game over");
            System.exit(0);
        }   
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Tabuleiro Basico");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.setContentPane(new JanelaJogo());
            janela.pack();
            janela.setResizable(false);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}