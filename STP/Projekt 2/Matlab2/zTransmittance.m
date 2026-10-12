classdef zTransmittance < discreteObject
    %object Summary of this class goes here
    %   Detailed explanation goes here
    
    properties
        n
        m
        a
        b
    end

    methods
        function o = zTransmittance(a, b)
            % a - vector to multiply u_hist by (starting with u(k-0))
            % b - vector to multiply y_hist by (starting with y(k-1))
            o.n = length(a);
            o.m = length(b);
            o.a = a;
            o.b = b;
            o.u_hist = zeros(1, o.n);
            o.y_hist = zeros(1, o.m);


        end

        function y = calc(o,u)
            %METHOD1 Summary of this method goes here
            %   Detailed explanation goes here
            o.u_hist = [u o.u_hist(1, 1:end-1)];
            y = o.a * o.u_hist' + o.b * o.y_hist';
            o.y_hist = [y o.y_hist(1, 1:end-1)];
        end
    end
end