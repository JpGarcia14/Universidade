# Projeto - Agente de Batalha Naval em Prolog

**Unidade Curricular:** Programação 3

**Trabalho realizado por:**
- João Pedro Lopes Garcia / número - 55440

-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

## O Projeto

O objetivo deste trabalho foi desenvolver um **agente computacional autónomo**, em **Prolog**, capaz de jogar o jogo **Batalha Naval** contra qualquer adversário compatível com o protocolo definido (outro agente ou um humano a atuar como *juiz* da jogo).

O foco principal do projeto centra-se :

* numa **gestão eficiente do estado do jogo**, sem recorrer a variáveis globais,
* e numa **estratégia de ataque inteligente**, que reage ao feedback recebido (`agua`, `tiro`, `afundado`) em vez de disparar aleatoriamente.

Toda a comunicação é feita exclusivamente através de **texto simples (stdin/stdout)**, respeitando rigorosamente o protocolo fornecido no enunciado.

---

## 1. Gestão de Estado

Como o Prolog não gere estado global de forma implícita, toda a informação do jogo é transportada explicitamente de turno em turno através de uma estrutura composta.
A “memória” completa do agente é representada pelo termo:

```
state(N, MyShips, Hist, Targets, Track)
```

### Significado de cada componente

### **N**

Dimensão do tabuleiro (NxN).
Por omissão, o valor utilizado é `N = 8`.

### **MyShips** 

Representa a frota do agente (tabuleiro de defesa).
Cada navio é representado pelo termo:

```
navio(Nome, Vivas, Totais)
```

* `Nome`: identificador do navio (ex.: `fragata`, `destroyer`)
* `Vivas`: lista das coordenadas do navio que ainda não foram atingidas
* `Totais`: lista completa das coordenadas ocupadas pelo navio

Quando a lista `Vivas` fica vazia, o agente sabe que esse navio foi afundado e responde em conformidade.

---

### **Hist** 

Histórico de todos os disparos efetuados pelo agente no tabuleiro adversário, bem como os respetivos resultados.
Cada entrada tem a forma:

```
(Linha, Coluna, Estado)
```

onde `Estado` pode ser:

* `agua`
* `hit(NomeBarco)`
* `sunk(NomeBarco)`
* `win`

Este histórico é fundamental para garantir que o agente **nunca repete disparos** na mesma posição.

---

### **Targets** 

Lista de coordenadas prioritárias a atacar.
Sempre que o agente acerta num navio, as posições adjacentes são adicionadas a esta pilha, permitindo concentrar os disparos nas zonas mais promissoras.

---

### **Track** 

Estrutura responsável por controlar se o agente está a perseguir ativamente um navio específico.

Pode assumir os valores:

* `none` – nenhum navio em foco
* `track(Nome, Hits, Mode)`

  * `Nome`: navio atingido
  * `Hits`: lista das coordenadas já acertadas
  * `Mode`:

    * `hunt`
    * `destroy(Orient)` com `Orient ∈ {h, v}` (horizontal ou vertical)

É nesta estrutura que se encontra o núcleo da estratégia inteligente do agente.

---

## 2. Compilação e Execução

O projeto foi desenvolvido com **SWI-Prolog**.

### Execução

No terminal, na pasta do projeto, executar:


swipl -q -s agente.pl -g main -t halt

Este comando:

* remove o prompt interativo do Prolog,
* inicia diretamente o agente,
* garante que apenas são produzidas mensagens do protocolo do jogo.

O agente comunica exclusivamente via **stdin/stdout**


## 3. Instruções de jogo

1. **Configuração básica**

   ```
   init 8
   random
   vou eu
   ```

2. **Ataque do agente**
   O agente escreve, por exemplo:

   ```
   tiro 3 5
   ```

   O jogador verifica o seu tabuleiro e responde com:

   * `agua`
   * `tiro <barco>`
   * `afundado <barco>`

3. **Ataque do jogador**
   O jogador escreve ex:

   ```
   tiro 0 0
   ```

   O agente responde imediatamente com o resultado correspondente.

Este ciclo repete-se até que um dos jogadores perca todos os barcos.

---

## 4. Estratégia de Jogo – Inteligência Artificial

A estratégia do agente alterna dinamicamente entre dois modos principais: **Caça** e **Destruição**.

---

### 4.1 Modo Caça 

Este é o modo inicial do agente.

* Enquanto não existe qualquer pista, o agente dispara em coordenadas ainda não testadas, garantindo sempre que não repete tiros.
* Quando recebe a resposta:

  ```
  tiro <barco>
  ```

  o agente:

  * regista o acerto no histórico,
  * calcula as quatro posições adjacentes ortogonais (cima, baixo, esquerda, direita),
  * adiciona essas posições à lista `Targets`.

Este comportamento permite localizar rapidamente o resto do navio após o primeiro acerto.

---

### 4.2 Modo Destruição (Destroy)

Este modo é ativado quando o agente obtém **dois acertos no mesmo navio**, exceto nos casos:

* `submarino`
* `porta_avioes` (devido ao seu formato em T)

**Funcionamento:**

1. O agente infere a orientação do navio:

   * mesma linha → horizontal (`h`)
   * mesma coluna → vertical (`v`)
2. Entra em modo `destroy(Orient)`.
3. Passa a disparar apenas nas **extremidades da linha de acertos**, expandindo o ataque em ambas as direções.
4. Continua até receber:

   ```
   afundado <barco>
   ```

Este método reduz significativamente o número de jogadas necessárias para afundar navios lineares.

---

### 4.3 Otimização – Regra da Vizinhança

Sempre que um navio é afundado, o agente:

1. Termina imediatamente a perseguição desse navio.
2. Aplica a regra do jogo segundo a qual **os navios não se podem tocar, nem nos cantos**.
3. Marca automaticamente todas as células adjacentes (incluindo diagonais) como `agua` na sua memória interna.

Esta otimização elimina disparos impossíveis e acelera a procura pelos barcos restantes.

---

## 5. Conclusão

O projeto:

* cumpre integralmente o protocolo de comunicação,
* respeita todas as regras de posicionamento,
* gere corretamente o estado do jogo,
* e implementa uma estratégia de ataque eficiente baseada em inferência.

