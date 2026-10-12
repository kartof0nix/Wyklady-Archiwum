classdef testClosedLoop < matlab.unittest.TestCase

    methods (Test)

        function testPRegulatorPlantStep(testCase)
            % plant y(k) = u(k)
            plant = zTransmittance([1], [0]);
            reg = PRegulator(1);
            loop = ClosedLoop(reg, plant);

            y = loop.calc(1);
            testCase.verifyEqual(y, 1, 'AbsTol', 1e-12);

            % histories updated (new values appended at end)
            testCase.verifyGreaterThanOrEqual(length(loop.y_hist), 1);
            testCase.verifyGreaterThanOrEqual(length(loop.u_hist), 1);
            testCase.verifyEqual(loop.y_hist(end), y, 'AbsTol', 1e-12);
            testCase.verifyEqual(loop.u_hist(end), loop.u, 'AbsTol', 1e-12);
        end


        function testPRegulatorDynamics(testCase)
            plant = zTransmittance([1], [0]);
            reg = PRegulator(0.5);
            loop = ClosedLoop(reg, plant);

            y1 = loop.calc(1);
            testCase.verifyEqual(y1, 0.5, 'AbsTol', 1e-12);

            y2 = loop.calc(1);
            testCase.verifyEqual(y2, 0.25, 'AbsTol', 1e-12);

            % history stores recent values with newest at the end
            testCase.verifyGreaterThanOrEqual(length(loop.y_hist), 2);
            testCase.verifyGreaterThanOrEqual(length(loop.u_hist), 2);
            testCase.verifyEqual(loop.y_hist(end), y2, 'AbsTol', 1e-12);
            testCase.verifyEqual(loop.y_hist(end-1), y1, 'AbsTol', 1e-12);
            testCase.verifyEqual(loop.u_hist(end), loop.u, 'AbsTol', 1e-12);
        end

    end
end
