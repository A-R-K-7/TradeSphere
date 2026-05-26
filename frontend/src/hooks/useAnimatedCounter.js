import { useState, useEffect, useRef } from 'react';

export const useAnimatedCounter = (targetValue, duration = 1500, decimals = 2) => {
  const [displayValue, setDisplayValue] = useState(0);
  const startValue = useRef(0);
  const frameRef = useRef(null);

  useEffect(() => {
    if (targetValue === null || targetValue === undefined) return;

    const target = typeof targetValue === 'string' ? parseFloat(targetValue) : targetValue;
    if (isNaN(target)) return;

    const start = startValue.current;
    const diff = target - start;
    const startTime = performance.now();

    const animate = (currentTime) => {
      const elapsed = currentTime - startTime;
      const progress = Math.min(elapsed / duration, 1);

      // Ease-out cubic
      const eased = 1 - Math.pow(1 - progress, 3);
      const current = start + diff * eased;

      setDisplayValue(Number(current.toFixed(decimals)));

      if (progress < 1) {
        frameRef.current = requestAnimationFrame(animate);
      } else {
        startValue.current = target;
      }
    };

    frameRef.current = requestAnimationFrame(animate);

    return () => {
      if (frameRef.current) {
        cancelAnimationFrame(frameRef.current);
      }
    };
  }, [targetValue, duration, decimals]);

  return displayValue;
};
