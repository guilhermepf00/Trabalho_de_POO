package jogo;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import static java.lang.Integer.parseInt;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import model.Principal;

public class GerenciarArquivos {
    private static final Path ARQUIVO_SAVE = Paths.get("src/arquivos/save.dat");
    private static final Path ARQUIVO_RANKING = Paths.get("src/arquivos/ranking.txt");
    public record EntradaRanking(String nome, int pontos) {}
    
    public static void arquivoExiste( Path caminho ) throws IOException{
        if( Files.exists( caminho ) == false ){
            Files.createFile( caminho );
        }
    }
    
    public static void salvarJogo( Principal jogador ){
        if( jogador == null )
            throw new IllegalArgumentException("Algo deu errado");
        if( jogador.getVida() <= 0 ){
            System.out.println("Não é possível salver com o jogador morto");
            return;
        }
        jogador.setQuantidadeBombasSimultâneas( 1 );
        jogador.setRaioDeExplosão( 2 );
        try{
            arquivoExiste( ARQUIVO_SAVE );
            try ( ObjectOutputStream save = new ObjectOutputStream( new BufferedOutputStream( Files.newOutputStream( ARQUIVO_SAVE ) ) ) ) {
                save.writeObject( jogador );
            } 
        }catch (IOException e) {
            System.out.println("Erro ao salvar o jogo: " + e.getMessage());
        }
    }
    
    public static Principal carregarJogo(){
        try{
            arquivoExiste( ARQUIVO_SAVE );
            if( Files.size( ARQUIVO_SAVE ) == 0 )
                return null;
            
            try ( ObjectInputStream save = new ObjectInputStream( new BufferedInputStream( Files.newInputStream( ARQUIVO_SAVE ) ) ) ) {
                return (Principal) save.readObject();
            } catch (ClassNotFoundException ex) {
                System.getLogger(GerenciarArquivos.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
            } 
        } catch (IOException e) {
            System.out.println("Erro ao carregar o jogo: " + e.getMessage());
        }
        return null;
    }
    
    public static void registrarRanking( Principal jogador ){
        String escrever = jogador.getNome() + "................." + jogador.getPontos() + System.lineSeparator();
        
        try{
            arquivoExiste( ARQUIVO_RANKING );
            Files.writeString( ARQUIVO_RANKING , escrever, StandardCharsets.UTF_8, StandardOpenOption.APPEND );
        }catch (IOException e){
            System.out.println("Erro ao salvar o jogo: " + e.getMessage());
        }
    }
    
    public static List<EntradaRanking> lerRanking(){
        List<EntradaRanking> lista = new ArrayList<>();
        try{
            arquivoExiste( ARQUIVO_RANKING );
            
            for(String linha : Files.readAllLines( ARQUIVO_RANKING, StandardCharsets.UTF_8 )){
                if( linha == null || linha.isBlank() || linha.isEmpty() )
                    continue;
                
                String[] partes = linha.split("\\.{2,}", 2);
                if (partes.length < 2) {
                    continue;
                }
                String nome = partes[0].trim();
                int pontos = parseInt( partes[1].trim() );
                lista.add( new EntradaRanking( nome, pontos ) );
            }
            lista.sort( Comparator.comparingInt( EntradaRanking :: pontos ).reversed() );
        } catch (IOException | NumberFormatException e) {
            System.out.println("Erro ao ler rankign " + e.getMessage());
        }
        return lista;
    }
}
