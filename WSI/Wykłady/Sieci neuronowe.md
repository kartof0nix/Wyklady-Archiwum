### Hype'y
Obecny zaczął się od OpenAI i od transformerów.

# Podstawy

### Neuron liniowy
Rozpoznaje wektor wejściowy
X = $[x_1, x_2, ..., x_n]^T$
Posiada zapamiętane współczynniki wagowe:
$W = [w_1, w_2, ..., w_n]^n$
I zwraca skalar $y$

$y$ = $X \cdot W$



**Trzeba się odnieść do poprzedniego~ slajdu żeby znależć prostą**

Prosta klasyfikacyjna w postaci $w_1 x_1 + w_2 x_2 + ... + w_n x_n = 0$

Tutaj żeby znaleźć tą prostą:
1. Inicjalizujemy wagi losowo.
2. Mnożę wejścia przez wagi i dostaję Y.
3. Chcę korygować tak żeby prosta miała lepszy warunek

Kiedy najwyższe wyjście? 

Z założeniem znormalizowania obu, $y = cos(\phi)$ między wektorami W i Y

TO na co mamy duży wpływ to wektor wag wejściowych itd...

#### Reguła delta
Inicjalizacja losowa.

$\delta = z - y$
czyli róznica tego co chcemy a otrzymanego wyniku
$\delta = 0$ jest dokładnie to co chcemy
$\delta > 0$ mamy za mały  duży wynik



Intuicja:
$W' = W + \eta \delta X$
Czyli duży X powinien dawać duży wynik.
Jak chcemy zwiększyć wynik to latwo.

Jak chcemy zmniejszyć wynik to od X odejmniemy dużo.


Y - wyjście policzone. w

#### Bias
Można zapisywać:
$$y = x * \theta + B = X * \theta $$
gdzie $X = [x, 1]$
#### funkcje aktywacji:
Pewnie są nieliniowe.
Mogą pomagać jakieś fajne właściwości modelu zachować.

##### Funkcje sigmoidalne

Powszechnie stosowane dawno.
Nasycają się większość domeny.

Te wagi można znajdować metodami gradientowymi. Zadanie optymalizacji - wektor wag minimalizujący błędy.

#### Metoda ReLU
W większości stoduje się ReLU.
Jest kombinacją dwóch liniowych funkcji.
Korzystając z metod gradeintowych bardzo dobrze to działa.

Bardziej skomplikowana architektura -> bardziej skomplikowany wektor wag.

## Metody szukania wag w sieci

Gdy mamy sieć nie można tak od razu na podstawie wyjścia stwierdzić wag.


## Perceptrion 2-warstwowy
Mamy jeden perceptron z funkcją nieliniową i potem znowu.

