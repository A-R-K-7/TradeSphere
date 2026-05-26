import { motion } from 'framer-motion';

const GlassCard = ({ children, className = '', hover = true, padding = true, tone = '', ...props }) => {
  return (
    <motion.div
      className={`glass-card ${tone ? `tint-${tone}` : ''} ${hover ? 'glass-hover' : ''} ${!padding ? '!p-0' : ''} ${className}`}
      {...props}
    >
      {children}
    </motion.div>
  );
};

export default GlassCard;
