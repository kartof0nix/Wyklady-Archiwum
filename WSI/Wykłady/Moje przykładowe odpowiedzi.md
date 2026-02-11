
## Wykład 4


## I. Podstawy i model gry (pytania koncepcyjne)

1. Wyjaśnij, czym jest **deterministyczna dwuosobowa gra o sumie zerowej z pełną informacją** i podaj przykłady takich gier.  
    Omów znaczenie każdego z tych przymiotników.
    
Deterministyczna gra dwuosobowa o sumie zerowej z pełną informacją to gra w uczestniczy dwóch graczy i na podstawie ich ruchów następny stan jest jednoznacznie zdefiniowany, a zysk jednego gracza jest stratą drugiego.

Konkretnie, w przypadku gier w postaci ekstensywnej, przy zdefiniowaniu:
- S - Przestrzeń stanów gry
- P : S -> lista S - możliwe ruchy
- T - stany terminalne
- w(s), s należy do T - funkcja wypłaty
Jeden gracz dąży do maksymalizowania w(s) a drugi zminimalizowania, więc mają sprzeczne interesy.
Gracze wykonują naprzemiennie ruchy, znając konkretnie obecny stan gry, a każdy ruch jest deterministyczny.

W przypadku gier w postaci strategicznej, oznacza to że ponownie, zysk jednego gracza to strata drugiego, a funkcja wypłaty jest znana i deterministyczna dla każdej par strategii podjętych przez graczy. 
  
Przykłady takich gier:
- szachy
- warcaby
- go
    
2. Opisz formalny model deterministycznej gry dwuosobowej  
    ⟨S, P, s₀, T, w⟩  
    oraz wyjaśnij rolę każdego z jego elementów w kontekście budowy drzewa gry.

Jak w poprzednim pytaniu:
- S - Przestrzeń stanów gry
- P : S -> lista S - możliwe ruchy
- T - stany terminalne
- w(s), s należy do T - funkcja wypłaty

S określa przestrzeń możliwych stanów, np. ustawienia pionków i kolej gracza
P określa przejścia między stanami, czyli legalne ruchy graczów
s_0 określa stan początkowy, czyli początkowe ułożenie pionkó→w
T określa każdy możliwy stan końcowy, czyli remisy albo wygrane jednego i przegrane drugiego gracza
W określa który gracz wygrał daną grę.

3. Wyjaśnij, dlaczego **rozwiązaniem gry nie jest pojedynczy ruch, lecz strategia**.  
    Odnieś się do pojęcia przeciwnika grającego optymalnie.
Pojedyńczy ruch nie determinuje końca gry, jedynie następny stan gry.
Rozwiązanie, czyli strategia wygrywająca, musi zakładać wszystkie możliwe ruchy przeciwnika, a konkretnie jego najlepszy ruch w jego stanie - który, ponownie, zależy od naszej strategi po jego ruchu.
Dlatego nie da się okreslić czy ruch jest wygrywający, tylko strategia.

---

## II. Przegląd wyczerpujący i jego ograniczenia

4. Na czym polega **przegląd wyczerpujący drzewa gry**?  
    Wyjaśnij, dlaczego gwarantuje znalezienie strategii optymalnej.

Powoduje rozpatrzenie każdej możliwej kombinacji ruchów, więc znajdzie tą, w której zakładając optymalne ruchy przeciwnika nasza funkcja wypłaty jest największa.

5. Przeanalizuj **złożoność obliczeniową przeglądu wyczerpującego**  
    i wyjaśnij, dlaczego metoda ta jest niepraktyczna dla gier takich jak szachy.
W zależności od implementacji:
- Jeśli pamiętamy wierzchołki odwiedzone, złożoność ta wynosi O(|S|+|P|) ponieważ każdy stan gry oraz przejście rozpatrzymy maksymalnie raz.
Jeśli jednak nie mamy jawnego dostepu do rozmiaru przestrzeni stanów możemy ją oszacowac za pomocą O(b^N) gdzie b to maksymalne rozgałęzienie(ilość przejść) a N to głębokość drzewa
Przykładowo w szachach byłoby to około 35^100, co jest niepraktyczne.

6. Wyjaśnij różnicę między **grafem stanów gry** a **drzewem gry**, które powstaje w wyniku przeglądu wyczerpującego lub Minimax.
    
graf stanów zawiera wszystkie możliwe ruchy dla każdego stanu a drzewo tylko optymalne.

## V. Algorytm α–β – rozumienie mechanizmu

14. Wyjaśnij ideę **odcinania α–β** i uzasadnij, dlaczego nie zmienia ono końcowego wyniku Minimax.

Odcinanie α–β występuje w sytuacji w której przodek znalazł ruch, który będzie dla niego bardziej optymalny niż ten, który jest obecnie rozpatrywany w wierzchołku lub dowolny lepszy.
Konkretnie:

Jeśli któryś przodek MIN znalazł wartość n (np. 3)
Obecnie jest rozpatrywany wierzchołek MAX, i znalazł on wartość m >= n (np. 5) ma on gwarancję, że strategia optymalna w tym wierzchołku będzie miała wartość przynajmniej m. Dla takiej strategi istnieją dwie możliwości.
a) Każdy wierzchołek na ścieżce do przodka jako optymalny ruch będzie miał wartość m, więc ojciec nie wybierze m, ponieważ n <= m
b) Któryś z wierzchołków na ścieżce do przodka będzia miał inny optymalny ruch.

W obu przypadkach wierzchołek MAX nie będzie w strategii optymalnej, więc nie ma sensu rozważac innych jego dzieci. 
Analogicznie działa to dla przodka MAX i wierzchołka MIN.
Dlatego też jest para argumentów : α–β 
- α to najlepszy (największy) ruch wierzchołka MAX
- β  to najlepszy (najmniejszy) ruch  wierzchołka MIN



15. Dlaczego kolejność analizowanych ruchów ma **kluczowe znaczenie** dla skuteczności algorytmu α–β?
Ponieważ gdy rozpatrujemy dzieci w kolejności takiej, w której za każdym razem poprawiają one strategię optymalną przodka to żaden nie zostanie odcięty, gdy jeśli jako pierwszy trafimy wierzchołek optymalny wszystkie inne zostaną odcięte.

Dla przykładu:
```mermaid
graph TD

1 --- 2
2 --- 3
2 --- 4
1 --- 10
10 --- 11



```

Gdy:
- s_0 = 1 
- zaczyna MAX
- w(3) = 3, w(4)=4, w(11)=11
Gdy najpierw rozpatrzymy wierchołki 2, 3, 4, a potem 10, 11 przejdziemy po całym grafie
Gdy najpiew rozpatrzymy wierzchołki 10, 11, a potem drugie poddrzewo odetniemy już wierzchołek 4 po wejściu do 3

Gdy zamiast stanów terminalnych te wierzchołki byłyby całymi podgrafami, oznaczałoby to nie-wchodzenie w jedno poddrzewo, co mogłoby znacznie zwiększyć skuteczność

15. Porównaj złożoność obliczeniową Minimax i Minimax z odcinaniem α–β w najlepszym i najgorszym przypadku.
    
Przy estymowaniu złożoności zakładam odcinanie na głębokości N i brak stanów terminalnych płycej.
Najlepsza złożonosć: O(b*N^2*) - za pierwszym razem znajdziemy strategię optymalną, i dla każdego wierzchołka na ścieżce o długości N, dla każdego z b dzieci po pierwszym znalezieniu jakiejś gorszej strattegi odetniemy całe poddrzewo

Najgorsza złożonosć : O(b^N) - ponieważ nic nie odetniemy
## VII. Przekrojowe pytania „na zrozumienie”

21. Wyjaśnij, dlaczego **przeszukiwanie w grach** różni się istotnie od klasycznego przeszukiwania problemów bez przeciwnika.
    
22. Jaką rolę odgrywają:
    
    - iteracyjne pogłębianie,
        
    - heurystyki kolejności ruchów,
        
    - książki otwarć i końcówek  
        w praktycznych programach grających?
        
23. Porównaj podejście klasyczne (Minimax + α–β) z podejściem zastosowanym w AlphaGo i AlphaGo Zero.  
    Wyjaśnij, dlaczego klasyczne algorytmy były niewystarczające dla gry w Go.
    

---

## VIII. Pytanie typu „syntetyczne” (bardzo egzaminowe)

24. Omów **ograniczenia algorytmów Minimax i α–β** oraz wyjaśnij, dlaczego w praktyce konieczne jest łączenie:
    

- heurystyk,
    
- ograniczonej głębokości,
    
- wiedzy eksperckiej,
    
- oraz (w nowszych rozwiązaniach) uczenia maszynowego.
    
