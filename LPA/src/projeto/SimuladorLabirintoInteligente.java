package projeto;

import java.util.Random;
import java.util.Scanner;

public class SimuladorLabirintoInteligente {

   
    static char[][] labirinto;
    static int jogadorX, jogadorY;
    static int saidaX, saidaY;
    static int movimentosRestantes;
    static int visualizacoesRestantes = 3;
    static int pontuacao = 0;
    static boolean venceu = false;
    static Random random = new Random(); 
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("=== 🧩 SIMULADOR DE LABIRINTO INTELIGENTE ===");
        System.out.println("Objetivo: Chegue à saída (S) coletando itens (*) e evitando paredes (#).");


        selecionarDificuldade(sc);


        int movimentosMinimos = calcularDistanciaMinima();
        if (movimentosMinimos == -1) {
            System.out.println("❌ Erro: Não existe caminho possível entre P e S! Fim do jogo.");
            return;
        }

       
        configurarLimites(sc, movimentosMinimos);
        
        System.out.println("\n--- JOGO INICIADO ---");
        System.out.println("Tamanho: " + labirinto.length + "x" + labirinto[0].length);
        System.out.println("Movimentos disponíveis: " + movimentosRestantes);
        System.out.println("Visualizações disponíveis: " + visualizacoesRestantes);


        System.out.println("\n--- VISUALIZAÇÃO INICIAL DO LABIRINTO ---");
        exibirLabirintoInterno(); 
        
        boolean jogando = true;


        while (jogando) {
            System.out.println("\n===== MENU (Mov. Restantes: " + movimentosRestantes + ") =====");
            System.out.println("1 - Mover (W/A/S/D)");
            System.out.println("2 - Exibir labirinto (" + visualizacoesRestantes + " restantes)");
            System.out.println("3 - Sair do jogo");
            System.out.print("Escolha uma opção: ");

           
            if (!sc.hasNextInt()) {
                System.out.println("Opção inválida! Digite um número de 1 a 3.");
                sc.next(); 
                continue;
            }

            int opcao = sc.nextInt();
            sc.nextLine(); 

            switch (opcao) {
                case 1:
                    moverJogador(sc);
                    break;
                case 2:
                    exibirLabirintoComCusto(); 
                    break;
                case 3:
                    System.out.println("Você desistiu do jogo!");
                    jogando = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
                    break;
            }

            
            if (venceu) {
                System.out.println("\n🎉 PARABÉNS! Você encontrou a saída!");
                jogando = false;
            } else if (movimentosRestantes <= 0) {
                System.out.println("\n❌ Fim de jogo! Você ficou sem movimentos.");
                jogando = false;
            }
        }

       
        calcularPontuacao();
        System.out.println("\n=== RESULTADO FINAL ===");
        System.out.println("Vitória: " + (venceu ? "Sim" : "Não"));
        System.out.println("Pontuação final: " + pontuacao);
        System.out.println("Movimentos restantes: " + (venceu && movimentosRestantes > 0 ? movimentosRestantes : 0));
        System.out.println("Visualizações restantes: " + visualizacoesRestantes);
        sc.close();
    }

 
    static void configurarLimites(Scanner sc, int movimentosMinimos) {
        System.out.println("\n--- CONFIGURAÇÃO DE LIMITES ---");
        System.out.println("O mínimo de movimentos necessários é: " + movimentosMinimos);
        
        System.out.print("Defina seu limite de MOVIMENTOS (Recomendado: " + movimentosMinimos + "): ");
        if (sc.hasNextInt()) {
            movimentosRestantes = sc.nextInt();
        } else {
            System.out.println("Valor inválido. Usando o mínimo recomendado: " + movimentosMinimos);
            movimentosRestantes = movimentosMinimos;
            sc.next(); 
        }
        sc.nextLine(); 

      
        System.out.print("Defina seu limite de VISUALIZAÇÕES (Padrão era 3): ");
        if (sc.hasNextInt()) {
            visualizacoesRestantes = sc.nextInt();
        } else {
            System.out.println("Valor inválido. Usando o padrão: 3");
            visualizacoesRestantes = 3;
            sc.next(); 
        }
        sc.nextLine(); 
    }

    // ======= 1. SELEÇÃO DE DIFICULDADE E GERAÇÃO =======
    static void selecionarDificuldade(Scanner sc) {
        System.out.println("\nSelecione o nível de dificuldade:");
        System.out.println("1 - Fácil (10x10)");
        System.out.println("2 - Médio (20x20)");
        System.out.println("3 - Difícil (30x30)");
        System.out.print("Escolha: ");

        int nivel = 1; 
        if (sc.hasNextInt()) {
            nivel = sc.nextInt();
            sc.nextLine(); 
        } else {
             System.out.println("Nível inválido. Padrão: Fácil (10x10).");
             sc.next();
        }

        int tamanho = 10;
        if (nivel == 2) tamanho = 20;
        else if (nivel == 3) tamanho = 30;
        else System.out.println("Nível inválido ou Fácil escolhido. Gerando 10x10.");
        
        labirinto = gerarLabirintoAleatorio(tamanho);
    }

    
    static char[][] gerarLabirintoAleatorio(int tamanho) {
        char[][] novoLabirinto;
        int maxTentativas = 100;
        int tentativas = 0;

        do {
            tentativas++;
            novoLabirinto = new char[tamanho][tamanho];

           
            for (int i = 0; i < tamanho; i++) {
                for (int j = 0; j < tamanho; j++) {
                    if (i == 0 || i == tamanho - 1 || j == 0 || j == tamanho - 1) {
                        novoLabirinto[i][j] = '#'; 
                    } else {
                        novoLabirinto[i][j] = '.'; 
                    }
                }
            }

            // Define Posições Fixas para P e S
            jogadorX = 1; 
            jogadorY = 1;
            saidaX = tamanho - 2;
            saidaY = tamanho - 2;
            novoLabirinto[jogadorX][jogadorY] = 'P';
            novoLabirinto[saidaX][saidaY] = 'S';

         
            int numCelulas = tamanho * tamanho;
            int numParedes = (int) (numCelulas * 0.25); 
            int numItens = 3;

            for (int k = 0; k < numParedes + numItens; k++) {
                int randX, randY;
                
                // Encontra um ponto vazio que não seja P ou S
                do {
                    randX = random.nextInt(tamanho - 2) + 1; 
                    randY = random.nextInt(tamanho - 2) + 1;
                } while (novoLabirinto[randX][randY] != '.'); 

                if (k < numParedes) {
                    novoLabirinto[randX][randY] = '#';
                } else {
                    novoLabirinto[randX][randY] = '*';
                }
            }
            
            
            labirinto = novoLabirinto;
            
        } while (calcularDistanciaMinima() == -1 && tentativas < maxTentativas);

        if (tentativas >= maxTentativas) {
             System.out.println("🚨 Aviso: Geração complexa. Usando labirinto simples com caminho garantido.");
             return gerarLabirintoGarantido(tamanho); 
        }

        return novoLabirinto;
    }

  
    static char[][] gerarLabirintoGarantido(int tamanho) {
        char[][] novoLabirinto = new char[tamanho][tamanho];

        for (int i = 0; i < tamanho; i++) {
            for (int j = 0; j < tamanho; j++) {
                if (i == 0 || i == tamanho - 1 || j == 0 || j == tamanho - 1) {
                    novoLabirinto[i][j] = '#';
                } else if (i == j) { 
                    novoLabirinto[i][j] = '.'; 
                } else if (random.nextInt(100) < 20) { 
                    novoLabirinto[i][j] = '#'; 
                } else {
                    novoLabirinto[i][j] = '.';
                }
            }
        }
        
        jogadorX = 1; 
        jogadorY = 1;
        saidaX = tamanho - 2;
        saidaY = tamanho - 2;

        novoLabirinto[jogadorX][jogadorY] = 'P';
        novoLabirinto[saidaX][saidaY] = 'S';
        
       
        novoLabirinto[3][3] = '*';
        
        return novoLabirinto;
    }



    static void exibirLabirintoComCusto() {
        if (visualizacoesRestantes > 0) {
            visualizacoesRestantes--;
            System.out.println("\n--- LABIRINTO (Custo: 1 Visualização) ---");
            exibirLabirintoInterno();
            System.out.println("Visualizações restantes: " + visualizacoesRestantes);
        } else {
            System.out.println("❌ Sem visualizações restantes!");
        }
    }
    
  
    static void exibirLabirintoInterno() {
         for (int i = 0; i < labirinto.length; i++) {
            for (int j = 0; j < labirinto[i].length; j++) {
                if (i == jogadorX && j == jogadorY)
                    System.out.print("@ "); 
                else
                    System.out.print(labirinto[i][j] + " "); 
            }
            System.out.println();
        }
    }


    // ======= 3. MOVER JOGADOR =======
    static void moverJogador(Scanner sc) {
        System.out.print("Digite a direção (W=↑, A=←, S=↓, D=→): ");
        if (!sc.hasNext()) return;
        
        char dir = Character.toUpperCase(sc.next().charAt(0));

        int novoX = jogadorX, novoY = jogadorY;
        switch (dir) {
            case 'W': novoX--; break;
            case 'S': novoX++; break;
            case 'A': novoY--; break;
            case 'D': novoY++; break;
            default:
                System.out.println("Direção inválida!");
                return;
        }

        // Verifica se o novoX/novoY é válido
        if (novoX < 0 || novoX >= labirinto.length || novoY < 0 || novoY >= labirinto[0].length) {
            System.out.println("❌ Fora dos limites!");
            return;
        } else if (labirinto[novoX][novoY] == '#') {
            System.out.println("🚧 Parede à frente!");
            return;
        }

 
        jogadorX = novoX;
        jogadorY = novoY;
        movimentosRestantes--;

       
        if (labirinto[jogadorX][jogadorY] == '*') {
            System.out.println("✨ Você coletou um item! (+10 Pontos, +1 Visualização)");
            pontuacao += 10;
            visualizacoesRestantes++;
            labirinto[jogadorX][jogadorY] = '.'; 
        }

       
        if (labirinto[jogadorX][jogadorY] == 'S') {
            venceu = true;
        }

        System.out.println("✅ Movimento realizado!");
    }

    // ======= 4. CALCULAR PONTUAÇÃO =======
    static void calcularPontuacao() {
        if (venceu) pontuacao += 50;
        pontuacao += movimentosRestantes * 2;
        pontuacao += visualizacoesRestantes * 3;
    }

    
   
    static int calcularDistanciaMinima() {
        int tamanho = labirinto.length;
        int maxNos = tamanho * tamanho;
        
       
        int[][] filaSimples = new int[maxNos][3]; 
        int ponteiroInicio = 0;
        int ponteiroFim = 0; 

       
        boolean[][] visitado = new boolean[tamanho][tamanho];
        
      
        int[][] direcoes = {{1,0}, {-1,0}, {0,1}, {0,-1}};

   
        filaSimples[ponteiroFim][0] = jogadorX;
        filaSimples[ponteiroFim][1] = jogadorY;
        filaSimples[ponteiroFim][2] = 0;
        ponteiroFim++;
        visitado[jogadorX][jogadorY] = true;

      
        while (ponteiroInicio < ponteiroFim) {
          
            int x = filaSimples[ponteiroInicio][0];
            int y = filaSimples[ponteiroInicio][1];
            int dist = filaSimples[ponteiroInicio][2];
            ponteiroInicio++;

            // Chegou ao destino 'S'?
            if (x == saidaX && y == saidaY) return dist;

        
            for (int i = 0; i < direcoes.length; i++) {
                int novoX = x + direcoes[i][0];
                int novoY = y + direcoes[i][1];
                
            
                boolean dentroLimites = novoX >= 0 && novoX < tamanho && novoY >= 0 && novoY < tamanho;
                
                if (dentroLimites) {
                    
                    boolean naoVisitado = !visitado[novoX][novoY];
                    boolean naoEParede = labirinto[novoX][novoY] != '#';
                    
                    if (naoVisitado && naoEParede) {
                       
                        visitado[novoX][novoY] = true;
                        filaSimples[ponteiroFim][0] = novoX;
                        filaSimples[ponteiroFim][1] = novoY;
                        filaSimples[ponteiroFim][2] = dist + 1;
                        ponteiroFim++; 
                    }
                }
            }
        }
        return -1;
    }
}