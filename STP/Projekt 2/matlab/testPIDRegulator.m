classdef testPIDRegulator < matlab.unittest.TestCase

    methods (Test)

        function testIncrementalPIDZeroError(testCase)
            reg = PIDRegulator(1, 1, 1);
            u = reg.calc([0, 0]);
            testCase.verifyEqual(u, 0, 'AbsTol', 1e-12);
            testCase.verifyEqual(reg.u_hist, 0, 'AbsTol', 1e-12);
            testCase.verifyEqual(reg.y_hist, 0, 'AbsTol', 1e-12);
        end

        function testIncrementalPIDControlUpdate(testCase)
            reg = PIDRegulator(1, 0, 0);

            u1 = reg.calc([0, 1]);
            testCase.verifyEqual(u1, 1, 'AbsTol', 1e-12);

            u2 = reg.calc([0, 1]);
            testCase.verifyEqual(u2, 2, 'AbsTol', 1e-12);

            testCase.verifyEqual(reg.u_hist, [1, 2], 'AbsTol', 1e-12);
            testCase.verifyEqual(reg.y_hist, [0, 0], 'AbsTol', 1e-12);
        end

        function testIncrementalPIDThreeTerm(testCase)
            reg = PIDRegulator(1, -1, 0);

            u1 = reg.calc([0, 1]);
            testCase.verifyEqual(u1, 1, 'AbsTol', 1e-12);

            u2 = reg.calc([0, 1]);
            testCase.verifyEqual(u2, 1, 'AbsTol', 1e-12);

            u3 = reg.calc([0, 1]);
            testCase.verifyEqual(u3, 1, 'AbsTol', 1e-12);
        end

        function testClearHistory(testCase)
            reg = PIDRegulator(1, 0, 0);
            reg.calc([0, 1]);
            testCase.verifyNotEmpty(reg.u_hist);
            testCase.verifyNotEmpty(reg.y_hist);

            reg.clearHistory();
            testCase.verifyEmpty(reg.u_hist);
            testCase.verifyEmpty(reg.y_hist);
        end

    end
end
