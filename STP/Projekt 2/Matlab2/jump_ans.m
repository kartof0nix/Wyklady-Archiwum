function s = jump_ans(obj, D)

arguments (Input)
    obj discreteObject
    D int32
end

arguments (Output)
    s (1,:) double
end

        s = zeros(1, D);
        
        for i = 1:D
            s(i) = obj.calc(1);
        end

end