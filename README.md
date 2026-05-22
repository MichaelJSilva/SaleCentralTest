#  README.md

> ## Decisões :

---

###  Arquitetura :

* Arquitetura **MVI** , como é uma aplicação pequena, achei legal demonstrar conhecimentos em **MVI** pois é um tipo de arquitetura atual.
* Podia ter feito também no estilo **MVVM** , não mudaria tanta coisa além dos **Intents** e **Effects/Events**, porém acho que assim o código ficou mais limpo.
* Como é uma aplicação pequena só para ler e exibir vendas, resolvi fazer tudo localmente com o **Room**, usando entidades referentes a vendas e items das vendas , sendo uma relação de **1 Venda < N items**.
* A navegação foi feita com o **navigation compose**, pensei em usar o **navigation3** mas resolvi manter o navigation atual por experiencia.
* Não foi necessário um **DispatcherProvider** pros testes , visto que os **suspends** do **room** ja fazem a mudança pra **IO** e os atualizadores de estado que usam **viewModelScope** e derivados, ja trabalham dentro da **main** (quando necessario, o **dispatcher** é explicitado em testes).
* Para ações de tela, uso de **Intents** controlados por funções de **handleIntent** no **viewModel**, e **Effects** sendo recuperados pelo **Channel** de events.
* Testes de **state** foram escritos com o **turbine** em mente, e garantindo que tudo de fato esteja sendo testado.
* O banco **room** está sendo criado de forma simples e sem criptografia, por se tratar de um teste (e também para que fosse mais facil validar os dados pelo **database inspector**).
* Testes escritos com **Mockk** ( acho menos verboso que o **mockito**, e possuo mais facilidade pela experiencia previa)
* para **Migration**, adicionei um pedaço de codigo só pra mostrar onde ficaria, caso houvesse uma migration. Adicionei um teste para essa função, caso fosse um caso real.

---

###  UI:

* A UI foi feita em 2 passos, primeiro criei a estrutura, adicionei ao meu contexto do claude e fui estilizando cada **composable** que eu tinha separado (mais na seção de IA).
* Todas as strings estão no `strings.xml`, garantindo que se esse aplicativo precisasse de tradução, estaria pronto pra internacionalizar.
* As cores estão presentes no `Colors.kt`
* Tipografia e temas estão todos dentro da package de **theme**.
* A navegação da aplicação está presente em `SaleNavigation.kt` , contempla todos os **data objects** referentes a cada tela.
* Após a criação manual dos meus componentes, usei algumas ferramentas de design para ajudar com as cores (explico mais sobre a inspiração abaixo).
* Os icones poderiam ter sido mais assertivos, mas a biblioteca de icones extended do material design é muito grande, para o uso de só 2 ou 3 icones não vale a pena.
* Todas as telas possuem previews nos respectivos arquivos.
* Adicionei um botão de delete para excluir compras, mas SOMENTE para mostrar a exclusão de itens no banco, visto que no cenario de vida real, uma venda nunca é excluida depois de paga, é estornada por motivos de historico. Podia ter resolvido com uma exclusão logica via campo em banco, mas resolvi não aprofundar demais.

---

###  Uso de inteligencia artificial:

* O **Code** me ajudou em algumas coisas, basicamente complementando meu trabalho, de forma que com os contextos certos, o gasto de **tokens** pôde ser mais baixo. (tarefas de escrita simples **Sonnet** e tarefas mais complexas **Opus**)
* Fiz uso do **claude code** para algumas coisas mais "braçais", criei o arquivo de contexto `Claude.MD` na raiz do projeto, que vai estar disponivel para análise, adicionei as regras referentes ao que eu precisava.
* Uso para auxilio na escrita de **testes unitários** (priorizando a agilidade) e estilização de componentes.

---

###  GIT:

* Todo o historico de commits está no git.

---

###  Adicionais:

* No escopo não tinha descrito uma **tela de detalhes**, mas como eu ja tinha feito toda a aplicação, e o contexto estava bem estavel, consegui criar os **composables** e ajustar uma tela de detalhe de forma rapida.
* Para ajuda em cores, peguei um pouco da ideia do site da empresa, levando em conta a cor **ciano** do logo.