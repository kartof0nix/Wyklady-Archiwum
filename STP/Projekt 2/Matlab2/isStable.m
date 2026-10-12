function res= isStable(object)
arguments
    object discreteObject
end
arguments(Output)
    res logical
end
    T=200;
    y_zad = [zeros(1, 20), ones(1, T-20)];
    u=0;
    y=0;
    for i = 3:T
        y = object.calc(y_zad(i));
    end
    %object.y_hist
    %y_zad(end)
    res = (abs(y - y_zad(end)) < 0.5); % Check if the output remains below a threshold for stability
end