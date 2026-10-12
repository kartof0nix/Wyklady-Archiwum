classdef (Abstract) discreteObject < handle
    %object Summary of this class goes here
    %   Detailed explanation goes here
    
    properties
        u_hist
        y_hist 
    end

    methods (Abstract)
        y = calc(o,u)
    end

    methods
        function clearHistory(o)
            o.u_hist = [];
            o.y_hist = [];
        end
    end
end