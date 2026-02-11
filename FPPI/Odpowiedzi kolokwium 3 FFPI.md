
## Z czego wynika powstawianie napięcia kontaktowego między dwoma ciałami. Wytłumacz mechanizm jego powstawania. (0-3)

### Moja 2/3
Mechanizm powstawania napięcia kontaktowego między dwoma ciałami jest skutkiem różnych poziomów Fermiego. Gdy dwa ciała o różnych poziomach Fermiego stykają się ze sobą, nośniki, czyli dziury lub elektorny, dryfują i dyfuzują z ciała o większej koncentracji danego nośnika do mniejszej. W skutek tego powstaje obszar gdzie preważa potencjał donory lub akceptory - więc tworzy się różnica potencjałów.

### ChatGPT
Napięcie kontaktowe powstaje w wyniku **różnicy prac wyjścia (funkcji pracy)** dwóch stykających się ciał (najczęściej metalu i półprzewodnika lub dwóch różnych metali).

Po zetknięciu ciał elektrony przepływają z materiału o **mniejszej pracy wyjścia** do materiału o **większej pracy wyjścia**, aż do wyrównania poziomów Fermiego. Ten przepływ powoduje nagromadzenie ładunku po obu stronach styku, co prowadzi do powstania **wewnętrznego pola elektrycznego** przeciwdziałającego dalszemu przepływowi nośników.

W stanie równowagi ustala się różnica potencjałów – **napięcie kontaktowe**, które nie jest dostępne na zewnątrz obwodu, ale ma kluczowe znaczenie dla działania złączy (np. PN i Schottkiego).


## Jakiego rodzaju diodę preferowałbyś do detekcji napięcia zmiennego o możliwie dużej częstotliwości. Uzasadnij (0-3)
a) Si PN
b) Si Schottky ostrzowa
c) Si Schottky

### Moja (1/3)
Wolałbym diodę Si Schottkiego, ponieważ operuje ona na nośnikach większościowych. 

### Chat
**Uzasadnienie:**  
Dioda Schottky pracuje z udziałem **nośników większościowych**, dzięki czemu:

- nie występuje magazynowanie ładunku,
    
- czas przełączania jest bardzo krótki,
    
- pojemność złącza jest mała.
    

Wersja **ostrzowa** (punktowa) ma dodatkowo **minimalną powierzchnię złącza**, a więc jeszcze mniejszą pojemność pasożytniczą, co czyni ją najlepszym wyborem do detekcji sygnałów o bardzo wysokiej częstotliwości.

## Napięcie na diodzie Schottkiego spolaryzowanym w kierunku zaporowym zmienia się z -1 do -2. Pojemność różniczkowa wykazywana przez złącze: (0-2)pkt
a) Rośnie
b) Maleje
c) Nie ulega zmianie
**Wytłumacz**

### Moja 2/2
Pojemność różniczkowa maleje ponieważ rośnie szerokość strefy zubożałej, więc tak samo jak w klasycznym kondensatorze, wraz z wzrostem odległosci maleje pojemność

### Chat
**Wyjaśnienie:**  
Wraz ze wzrostem napięcia zaporowego rośnie **szerokość warstwy zubożonej**.  
Złącze można traktować jak kondensator płaski, dla którego:

C=εAdC = \varepsilon \frac{A}{d}C=εdA​

gdzie ddd jest szerokością warstwy zubożonej.  
Zwiększenie ddd powoduje **zmniejszenie pojemności**, dlatego pojemność różniczkowa malej

## Częstotliwość napięcia zmiennego na złączu metal-półprzewodnik o charakterze złącza Schottkiego rośnie z 1.1GHz do 2GHz. Pojemność różniczkowa wykazywana przez to złącze.(0-3pkt)
a) rośnie
b) maleje
c) nie ulega zmianie
### Moje (1/3)

**Wytłumacz**
Nie ulega zmianie, ponieważ złącze meal - półprzewodnik ma o wiele wyższą częstotliwość graniczną niż 2GHz, a częstotliwość nie zmienia znacząco pojemności różniczkowej

### Chat
**Poprawna odpowiedź: c) nie ulega zmianie**

**Uzasadnienie:**  
Pojemność różniczkowa złącza Schottkiego zależy od:
- napięcia polaryzacji,
- geometrii złącza,
- domieszkowania półprzewodnika

Nie zależy natomiast bezpośrednio od **częstotliwości sygnału**, o ile złącze nadąża za zmianami napięcia (co dla Schottkiego jest spełnione nawet w zakresie GHz). Zmiana częstotliwości nie zmienia szerokości warstwy zubożonej, a więc i pojemności.

### Syntencja
Pojemność zależy od:
- Napięcia polaryzacji
- Geometrii złącza
- Domieszkowania
Nie zależy od częstotliwości gdy ładunki nadążają za zmianą sygnału zmiennego, a częstotliwośc graniczna diody Schotkiego jest o rząd wielkości większa od paru GHz (czasami wyraża się nawet w THz).


## Które charakterystyki prądowo-napięciowe kształtem odpowiadają tranzystorowi MOSz zubożałym kanałem typu p (p-DMOS). Uzasadnij wybór (0-3pkt)

a) Dodatnie napięcie VGS zwiąksza prąd, dla 0V niezerowe I_D
b) Dodatnie napięcie VGS zwiąksza prąd, dla 0V zerowe I_D
c) Ujemne napięcie VGS zwiąksza prąd, dla 0V niezerowe I_D
d) Ujemne napięcie VGS zwiąksza prąd, dla 0V zerowe I_D
### Moje (0/3)
b) Dodatnie napięcie VGS zwiąksza prąd, dla 0V zerowe I_D
Dzieje się tak ponieważ dodatnie napięcie powoduje przyciąganie elektronów (nośników mniejszościowych) do bramki, co powoduje tworzenie kanału.




