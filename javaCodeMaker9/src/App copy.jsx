import React, { useState } from 'react';

// --- ROBUST PURE JAVASCRIPT HELPER FUNCTION ---
/**
 * A robust pure function to set a value at a deeply nested path in an object/array.
 * (Same as before - ensures immutability and safely creates missing nodes)
 */
const setNestedValue = (obj, path, value) => {
  if (path.length === 0) {
    return value;
  }
  const [key, ...restOfPath] = path;
  const currentVal = obj?.[key];
  const isArray = Array.isArray(obj);
  const newObj = isArray ? [...obj] : { ...obj };

  let nextContainer;
  if (currentVal !== undefined && currentVal !== null) {
    nextContainer = currentVal;
  } else {
    const isNextKeyIndex = typeof restOfPath[0] === 'number' || 
                           (typeof restOfPath[0] === 'string' && /^\d+$/.test(restOfPath[0]));
    nextContainer = isNextKeyIndex ? [] : {};
  }
  
  newObj[key] = setNestedValue(nextContainer, restOfPath, value);
  return newObj;
};
// -----------------------------------------------

// --- RECURSIVE JSON RENDERING COMPONENT (UPDATED) ---

/**
 * Renders JSON content and adds a "Select" button only next to object/array nodes.
 */
const JsonNodeRenderer = ({ data, currentPath = [], onSelectNode }) => {
  if (typeof data !== 'object' || data === null) {
    // Render primitive values (string, number, boolean)
    const displayValue = typeof data === 'string' ? `"${data}"` : String(data);
    return <span>{displayValue}</span>;
  }

  const isArray = Array.isArray(data);
  const items = isArray ? data.entries() : Object.entries(data);
  
  // Flag to determine if the "Select" button should be rendered
  const isContainer = typeof data === 'object' && data !== null;

  return (
    <ul style={{ listStyleType: 'none', paddingLeft: '15px', margin: 0 }}>
      {items.map(([key, value]) => {
        const keyDisplay = isArray ? key : `"${key}"`;
        const nextPath = [...currentPath, key];
        const valueIsContainer = typeof value === 'object' && value !== null;
        const parentPathString = nextPath.join('.');

        return (
          <li key={key} style={{ padding: '2px 0' }}>
            
            {/* 💥 Only render the button if the VALUE is an object or array */}
            {valueIsContainer && (
              <button 
                onClick={() => onSelectNode(parentPathString)}
                style={{ 
                  marginRight: '8px', 
                  padding: '2px 6px', 
                  fontSize: '10px', 
                  backgroundColor: '#28a745', 
                  color: 'white', 
                  border: 'none', 
                  borderRadius: '3px',
                  cursor: 'pointer'
                }}
              >
                Select
              </button>
            )}
            
            {/* Display the key/index */}
            <span style={{ color: isArray ? 'darkblue' : 'darkred', fontWeight: 'bold' }}>
              {isArray ? `[${keyDisplay}]` : `${keyDisplay}: `}
            </span>
            
            {/* Recurse for complex values or display simple values */}
            <JsonNodeRenderer 
              data={value} 
              currentPath={nextPath} 
              onSelectNode={onSelectNode}
            />
          </li>
        );
      })}
    </ul>
  );
};

// -----------------------------------------------

const JsonPathAdder = () => {
  const [data, setData] = useState();
  
  // State for user input
  const [parentPathInput, setParentPathInput] = useState('profile');
  const [newKeyInput, setNewKeyInput] = useState('metadata');
  const [newValueInput, setNewValueInput] = useState('{"status": "active"}');
  const [error, setError] = useState('');
  
  const handleSelectNode = (pathString) => {
    setParentPathInput(pathString);
    setNewKeyInput(''); 
    setNewValueInput('""'); 
    setError('');
  };

  const parsePath = (pathString) => pathString.split('.').filter(p => p.length > 0);

  const handleAddNode = () => {
    setError('');
    
    if (!newKeyInput.trim()) {
        setError("New Key cannot be empty.");
        return;
    }

    // 1. Parse the New Value
    let finalValue;
    try {
      finalValue = JSON.parse(newValueInput);
    } catch (e) {
      setError('Invalid JSON format for New Value.');
      return; 
    }

    // 2. Determine Paths
    const parentPath = parsePath(parentPathInput);
    const fullPath = [...parentPath, newKeyInput];

    // 3. Generate New JSON
    const newJson = setNestedValue(data, fullPath, finalValue);

    // 4. Update the state
    setData(newJson);
  };

  return (
    <div style={{ padding: '20px', fontFamily: 'Arial, sans-serif' }}>
      <h1>JSON Node Adder (Select Objects/Arrays Only) 🎯</h1>
      
      {/* --- Input Fields --- */}
      <div style={{ marginBottom: '15px', border: '1px solid #ccc', padding: '15px', borderRadius: '4px' }}>
        <h3>1. Define New Key/Value</h3>
        
        <label style={{ display: 'block', marginBottom: '5px' }}>
          New Key to Add:
          <input 
            type="text" 
            value={newKeyInput} 
            onChange={(e) => setNewKeyInput(e.target.value)} 
            style={{ width: '100%', padding: '8px', marginTop: '5px' }}
          />
        </label>
        
        <label style={{ display: 'block', marginBottom: '5px', marginTop: '10px' }}>
          New Value (Valid JSON):
          <textarea 
            value={newValueInput} 
            onChange={(e) => setNewValueInput(e.target.value)} 
            rows="3"
            style={{ width: '100%', padding: '8px', marginTop: '5px' }}
          />
        </label>
        
        <h3 style={{ marginTop: '20px' }}>2. Selected Parent Path</h3>
        <label style={{ display: 'block', marginBottom: '5px' }}>
          Parent Path (Selected or Typed):
          <input 
            type="text" 
            value={parentPathInput} 
            onChange={(e) => setParentPathInput(e.target.value)} 
            style={{ width: '100%', padding: '8px', marginTop: '5px', backgroundColor: '#e9ecef' }}
          />
        </label>

        {error && <p style={{ color: 'red', fontWeight: 'bold' }}>Error: {error}</p>}
        
        <button 
          onClick={handleAddNode} 
          disabled={!!error || !newKeyInput.trim()}
          style={{ 
            marginTop: '20px', 
            padding: '10px 15px', 
            backgroundColor: '#007bff', 
            color: 'white', 
            border: 'none', 
            borderRadius: '4px', 
            cursor: 'pointer',
            opacity: (!!error || !newKeyInput.trim()) ? 0.6 : 1
          }}
        >
          Add New Node at Selected Path
        </button>
      </div>
      
      {/* --- Display Generated JSON --- */}
      <h2>Generated JSON (Select only available on objects/arrays):</h2>
      <div style={{ 
        backgroundColor: '#f4f4f4', 
        padding: '15px', 
        borderRadius: '4px', 
        whiteSpace: 'pre-wrap', 
        wordBreak: 'break-all',
        border: '1px solid #ddd'
      }}>
        {/* Select Button for the Root Node */}
        <button 
            onClick={() => handleSelectNode('')} // Empty string for the root object
            style={{ 
              marginRight: '8px', 
              padding: '2px 6px', 
              fontSize: '10px', 
              backgroundColor: '#28a745', 
              color: 'white', 
              border: 'none', 
              borderRadius: '3px',
              cursor: 'pointer'
            }}
          >
            Select Root
        </button>
        <span style={{ fontWeight: 'bold' }}>ROOT:</span>
        <JsonNodeRenderer 
          data={data} 
          onSelectNode={handleSelectNode} 
        />
      </div>
    </div>
  );
};

export default JsonPathAdder;