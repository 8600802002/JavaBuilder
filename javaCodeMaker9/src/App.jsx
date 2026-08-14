import React, { useState } from 'react';
import javaF from './javaFeatures.json';
import initialJsonDataFile from './initialJsonData.json';
import classInitials from './classInitials.json';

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


const JsonPathAdder = () => {

  const initialJsonDataDefault = initialJsonDataFile;
  const javaFeatures = javaF;

  const [data, setData] = useState(initialJsonDataDefault);

  // State for user input
  const [parentPathInput, setParentPathInput] = useState('profile');
  const [newKeyInput, setNewKeyInput] = useState('JavaFeature');
  const [newValueInput, setNewValueInput] = useState('{"status": "active"}');
  const [error, setError] = useState('');
  const [newKey, setNewKey] = useState("");
  const [requestStatus, setRequestStatus] = useState("");

  //const [initialJsonData, setInitialJsonData] = useState(initialJsonDataDefault);
  const firstDropdownOptions = Object.keys(data);
  const javaFeaturesDropdownOptions = Object.keys(javaFeatures);
  const [dropdowns, setDropdowns] = useState([
    { selectedKey: "", fieldValues: {}, addedFields: {}, isFieldsOpen: false, currentPath: [] }
  ]);

  const handleSelectNode = (pathString) => {
    setParentPathInput(pathString);
    setNewKeyInput('');
    setNewValueInput('""');
    setError('');
  };

  const parsePath = (pathString) => pathString.split('.').filter(p => p.length > 0);


  const generateAndSendPayload = async () => {

    setRequestStatus('Sending data...');

    try {
      const response = await fetch('http://localhost:8080/testapi', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(data),
      });

      if (response.ok) {
        const stringResponse = await response.text();
        console.log('Server response as a string:', stringResponse);
        setRequestStatus('Data sent successfully! Server responded.');
      } else {
        setRequestStatus(`Failed to send data. Status: ${response.status}`);
      }
    } catch (error) {
      setRequestStatus(`An error occurred: ${error.message}`);
    }
  };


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

  const handleAddNewKey = () => {
    const key = newKey.trim();
    if (!key) return;
    if (data[key]) {
      setRequestStatus('Key already exists.');
      return;
    }
    setData(prev => ({
      ...prev,
      [key]: classInitials
    }));
    //setData(classInitials);
    setNewKey("");
    setRequestStatus('Key added!');
  };

  const handleFirstDropdownChange = (idx, key) => {
    setDropdowns(prev =>
      prev.map((d, i) =>
        i === idx
          ? {
            ...d,
            selectedKey: key,
            fieldValues: data[key] || {},
            addedFields: {},
            isFieldsOpen: false,
            currentPath: []
          }
          : d
      )
    );
  };

  const handleJavaFeatureDropdownChange = (idx, javaFeatureKey) => {

    const javaFeatureValue = javaFeatures[javaFeatureKey];

    setNewKeyInput(javaFeatureKey);
    setNewValueInput(JSON.stringify(javaFeatureValue, null, 2));
  }
  return (

    <div style={{ padding: '20px', fontFamily: 'Arial, sans-serif' }}>
      <h1>JSON Node Adder (Select Objects/Arrays Only) 🎯</h1>
      <div className="mb-6 flex items-center">
        <input
          type="text"
          value={newKey}
          onChange={e => setNewKey(e.target.value)}
          className="bg-gray-700 text-white rounded-lg py-2 px-4 focus:outline-none focus:ring-2 focus:ring-teal-500 transition duration-200 mr-2 w-full"
          placeholder="Enter new key name"
        />
        <button
          onClick={handleAddNewKey}
          className="bg-teal-400 text-gray-900 font-bold py-2 px-4 rounded-lg hover:bg-teal-600 focus:outline-none focus:ring-2 focus:ring-teal-500 transition duration-200"
        >
          Add
        </button>
      </div>

      {dropdowns.map((dropdown, idx) => {
        const fieldOptions = dropdown.selectedKey ? Object.keys(data[dropdown.selectedKey]) : [];

        return (<div key={idx} className="mb-6">
          {/* First Dropdown */}
          <label htmlFor={`first-dropdown-${idx}`} className="block text-sm font-medium mb-2 text-gray-300">
            Select a Key
          </label>
          <select
            id={`first-dropdown-${idx}`}
            value={dropdown.selectedKey}
            onChange={e => handleFirstDropdownChange(idx, e.target.value)}
            className="w-full bg-gray-700 text-white rounded-lg py-2 px-4 focus:outline-none focus:ring-2 focus:ring-teal-500 transition duration-200"
          >
            <option value="" disabled>-- Select a key --</option>
            {firstDropdownOptions.map(key => (
              <option key={key} value={key}>{key}</option>
            ))}
          </select>

          {/* Fields Input */}
          {dropdown.selectedKey && (

            <>
              <div style={{ marginBottom: '15px', border: '1px solid #ccc', padding: '15px', borderRadius: '4px' }}>

                <label htmlFor={`first-dropdown-${idx}`} className="block text-sm font-medium mb-2 text-gray-300">
                  Select a Java Feature to Add
                </label>
                <select
                  id={`first-dropdown-${idx}`}
                  value={dropdown.selectedKey}
                  onChange={e => handleJavaFeatureDropdownChange(idx, e.target.value)}
                  className="w-full bg-gray-700 text-white rounded-lg py-2 px-4 focus:outline-none focus:ring-2 focus:ring-teal-500 transition duration-200"
                >
                  <option value="" disabled>-- Select a key --</option>
                  {javaFeaturesDropdownOptions.map(key => (
                    <option key={key} value={key}>{key}</option>
                  ))}
                </select>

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
                    onChange={(e) => setParentPathInput(concat(e.target.value))}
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
                  data={data[dropdown.selectedKey]}
                  currentPath={[dropdown.selectedKey]}
                  onSelectNode={handleSelectNode}
                />
              </div>
            </>
          )}

        </div>);
      })}

























      {/* --- Display Generated JSON --- */}
      <h2>Final Generated JSON (Select only available on objects/arrays):</h2>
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
      <div className="space-y-4"><button
        onClick={generateAndSendPayload}
        className="w-full bg-teal-500 text-gray-900 font-bold py-3 px-4 rounded-lg hover:bg-teal-600 focus:outline-none focus:ring-4 focus:ring-teal-500 focus:ring-opacity-50 transition duration-300 transform hover:scale-105"
      >
        Generate & Send Payload
      </button>
      </div>
      {requestStatus && (
          <p className="mt-4 text-center text-sm font-semibold">
            <span className={requestStatus.includes('success') ? 'text-green-400' : requestStatus.includes('Failed') ? 'text-red-400' : 'text-yellow-400'}>
              {requestStatus}
            </span>
          </p>
        )}
    </div>
  );
};

export default JsonPathAdder;