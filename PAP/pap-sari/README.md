# PAP-02

## Plan projektu

Chcielibyśmy zgłosić propozycję tematu projektu (PAP26L): wyszukiwarka połączeń kolejowych.


Byłaby to aplikacja internetowa, korzystająca z danych udostępnianych przez przewoźników: [PKP otwarte dane](https://www.plk-sa.pl/klienci-i-kontrahenci/api-otwarte-dane
), [Ceske Drahy](https://ticket-api.cd.cz/
)

Aplikacja pozwalałaby użytkownikowi na wyszukiwanie połączeń, sortując je po czasie podróży lub cenie. Umożliwiałaby również wizualizację trasy na interaktywnej mapie. 
Przechowywałaby też dane o użytkownikach i ich ulubionych trasach.
Długoterminowym celem projektu byłoby stworzenie platformy która obsługuje wiele linii pociągowych i podsumowuje i formacje w jednym miejscu.

## Technologia
Byłaby to aplikacja webowa, podzielona na trzy wartswy: interfejs użytkownika, serwer i baza danych.
Zamierzamy korzystać z framework react + spring.

## Uruchamianie

To jest projekt w maven więc tak jak na slajdzie:
- `mvn compile` - Kompilujesz
- `mvn test` - Testy jednostkowe
- `mvn  spring-boot:run` - Uruchamianie SpringBootConsoleApplication.java

Inne funkcje static main można uruchomić z IDE lub jako pliki `.class` z katalogu `target`.

## Struktura

Poniżej zamieszczam najważniejsze informacje o strukturze kodu, interfejsach itp.

### Data - interfejsy i DAO do interakcji z danymi o pociągach

#### Data/Base - Interfejsy i dane abstrakcyjne

##### Xyz.java - Struktury danych

Czyi takie które nazywają się 'Train' 'Stop' itd.  
Ma być używane jako 'klasa podstawowa' - read only pociągi, stacje, postoje i rozkłady. Używamy ich żeby obsugiwać zapytania użytkownika, czyli cały front-end na nich właśnie się musi opierać.

##### XyzDao.java - Data Access Object

Interfejsy których używamy (będziemy używać) aby pobierać i aktualizować elementy z baz danych.
One są po to, że przekazujemy później programowi obiekt XyzDao a on może nie martwic się calym kodem tylko z XyzDao pobierać dane.



#### Data/Pkp

##### PkpXyz.java - Struktury danych
Implementacja interfejsu Xyz.java, czyli generowanie odpowiednich pól 'generic train' za pomocą danych przechowywanych w klasach. Może przechowywać więcej informacji z PKP api niż wyświetlamy po to, aby móc lepiej robić filtrowanie które pociągi to np. duplikaty.


##### PkpXyzDao.java - INTERFEJS! Data access object dla PkpXyz.java

Interfejs używany aby móc aktualizować te pola PkpXyz które nie są w klasie bazowej Xyz

##### PkpXyzDaoImpl.java - Implementacja interfejsu DAO

W końcu, mamy tu implementację interfejsu PkpXyzDaoImpl.java czyli właściwe metody realizujące interakcje z bazą danych.

## Wujostwo dobra rada

Nie wiem nudzi mi się więc dałom ale to tak ot tysiąc razy słyszeliście

### Interfejsy i polimorfizm

Pamiętajcie, nie wrzucać mi 1k linii do jednej klasy. Podzial na funkcje podklasy itp.
Dodatkowo można się zastanowić czy nie można podzielić interfejsu i implementacji, jak np. robię w Dao - DaoImpl.java, bo to dodatkowe punkty za skalowalność.
Działa to wtedy w podobny sposób jak pliki .h w C++.


### Nie pracujemy na gałęzi main
Głównie z powodu czystości repozytorium - praca na osobnej gałęzi pozwala grupować commit'y w jeden Merge Request co daje większe pole manewru.
Polecam też gdy pracujemy osobno, niezależnie od siebie, zrobić nową gałęź na dodanie naszych zmian i Merge Request gdy skończymy ale nie wymagam.

### Starsze rodzeństwo wszystko widzi
Zrobię automatyczne oznaczanie waszych commit'ów czy przechodzą testy automatyczne.
Jeśli nie przechodzi to Shame on You.


